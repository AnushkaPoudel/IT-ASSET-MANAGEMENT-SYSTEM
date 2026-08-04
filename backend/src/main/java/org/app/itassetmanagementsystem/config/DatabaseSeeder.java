package org.app.itassetmanagementsystem.config;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.enums.*;
import org.app.itassetmanagementsystem.model.*;
import org.app.itassetmanagementsystem.repository.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Seeds a demo dataset that is internally consistent with the real business
 * workflow (see AdminController / AssetAssignmentServiceImpl / RequestServiceImpl):
 *
 *  - An asset only becomes ASSIGNED or UNDER_REPAIR by going through a completed
 *    NEW_ASSET request that produces an ACTIVE AssetAssignment (mirrors assignAsset()).
 *  - REPAIR / RETURN / REPLACEMENT requests always reference an asset that
 *    currently has an ACTIVE assignment held by that same employee.
 *  - Only a RETURN request reaching COMPLETED closes an assignment (RETURNED)
 *    and frees the asset back to AVAILABLE (mirrors returnAsset()).
 *  - Only a REPLACEMENT request reaching COMPLETED closes the old assignment
 *    (RETURNED), marks the old asset DAMAGED, and opens a new ACTIVE
 *    assignment on a fresh AVAILABLE asset (mirrors replaceAsset()).
 *  - Only a REPAIR request reaching IN_PROGRESS puts the asset UNDER_REPAIR;
 *    reaching COMPLETED returns it to ASSIGNED. The assignment itself is
 *    never touched by a repair (mirrors startRepair()/completeRepair()).
 *
 * Because every ACTIVE or historical RETURNED assignment needs its own backing
 * "genesis" NEW_ASSET request (the assignment.request FK), the total number of
 * NEW_ASSET rows ends up larger than the handful you'd see in a hand-written
 * example. Those genesis requests are always COMPLETED, so they never show up
 * in the admin's PENDING_ADMIN queue — only the intentionally-varied requests
 * created in the "variety" phases below are visible there, and those are sized
 * close to the requested distribution.
 */
@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final AssetRepository assetRepository;
    private final RequestRepository requestRepository;
    private final AssetAssignmentRepository assignmentRepository;

    private final PasswordEncoder passwordEncoder;

    private final Random random = new Random();

    /** Which asset categories each employee currently holds via an ACTIVE assignment. */
    private final Map<Long, Set<AssetCategory>> employeeHoldings = new HashMap<>();

    private static final String DEMO_PASSWORD = "Password@123";
    private static final String ASSIGNED_BY = "System Administrator";

    private record Holding(Employee employee, Asset asset, AssetAssignment assignment) {}

    @Override
    public void run(String... args) {

        if (employeeRepository.count() > 1) {
            System.out.println("Database already contains sample data.");
            return;
        }

        System.out.println("=====================================");
        System.out.println("Starting Demo Database Seeder...");
        System.out.println("=====================================");

        List<Employee> employees = seedEmployees();
        List<Employee> staff = employees.stream()
                .filter(e -> e.getRole() == Role.EMPLOYEE)
                .toList();

        Deque<Asset> pool = new ArrayDeque<>(seedAssetPool(200));

        // ── Phase 1: establish 90 ACTIVE assignments (genesis = COMPLETED NEW_ASSET) ──
        List<Holding> activePool = new ArrayList<>();
        for (int i = 0; i < 90; i++) {
            Asset asset = pickAsset(pool);
            activePool.add(createGenesisHolding(asset, pickEmployeeForCategory(staff, asset.getCategory())));
        }

        // ── Phase 2: 20 historical assignments that were fully returned ────────────
        for (int i = 0; i < 20; i++) {
            Asset asset = pickAsset(pool);
            seedHistoricalReturn(asset, pickEmployeeForCategory(staff, asset.getCategory()));
        }

        // Carve the active pool into disjoint slices for each follow-on scenario.
        Iterator<Holding> cursor = activePool.iterator();

        // ── Phase 3: 15 assets currently under repair (IN_PROGRESS) ────────────────
        for (int i = 0; i < 15 && cursor.hasNext(); i++) {
            Holding h = cursor.next();
            convertToUnderRepair(h);
        }

        // ── Phase 4: repair request variety on assets still ASSIGNED ───────────────
        RequestStatus[] repairVariety = {
                RequestStatus.PENDING_MANAGER, RequestStatus.PENDING_ADMIN,
                RequestStatus.REJECTED, RequestStatus.COMPLETED, RequestStatus.COMPLETED,
        };
        for (RequestStatus status : repairVariety) {
            if (!cursor.hasNext()) break;
            addRepairVariety(cursor.next(), status);
        }

        // ── Phase 5: return request variety on assets still ASSIGNED ───────────────
        RequestStatus[] returnVariety = {
                RequestStatus.PENDING_MANAGER, RequestStatus.PENDING_ADMIN,
                RequestStatus.APPROVED, RequestStatus.APPROVED, RequestStatus.REJECTED,
        };
        for (RequestStatus status : returnVariety) {
            if (!cursor.hasNext()) break;
            addReturnVariety(cursor.next(), status);
        }

        // ── Phase 6: 8 completed replacements (old asset -> DAMAGED, new -> ASSIGNED) ──
        for (int i = 0; i < 8 && cursor.hasNext(); i++) {
            completeReplacement(cursor.next(), pickAsset(pool));
        }

        // ── Phase 7: replacement request variety, not yet actioned ─────────────────
        RequestStatus[] replacementVariety = {
                RequestStatus.PENDING_MANAGER, RequestStatus.PENDING_MANAGER,
                RequestStatus.PENDING_MANAGER, RequestStatus.PENDING_MANAGER,
                RequestStatus.PENDING_ADMIN, RequestStatus.PENDING_ADMIN,
                RequestStatus.PENDING_ADMIN, RequestStatus.PENDING_ADMIN,
                RequestStatus.REJECTED, RequestStatus.REJECTED, RequestStatus.REJECTED,
                RequestStatus.ON_HOLD,
        };
        for (RequestStatus status : replacementVariety) {
            if (!cursor.hasNext()) break;
            addReplacementVariety(cursor.next(), status);
        }

        // ── Phase 8: standalone NEW_ASSET requests still working through the queue ──
        RequestStatus[] newAssetVariety = {
                RequestStatus.PENDING_MANAGER, RequestStatus.PENDING_MANAGER, RequestStatus.PENDING_MANAGER,
                RequestStatus.PENDING_ADMIN, RequestStatus.PENDING_ADMIN, RequestStatus.PENDING_ADMIN,
                RequestStatus.REJECTED, RequestStatus.REJECTED,
                RequestStatus.ON_HOLD,
        };
        AssetCategory[] requestableCategories = {
                AssetCategory.LAPTOP, AssetCategory.MONITOR, AssetCategory.MOBILE_PHONE,
                AssetCategory.HEADSET, AssetCategory.DOCKING_STATION, AssetCategory.TABLET,
                AssetCategory.KEYBOARD, AssetCategory.SOFTWARE_LICENSE, AssetCategory.MOUSE,
        };
        for (RequestStatus status : newAssetVariety) {
            AssetCategory category = requestableCategories[random.nextInt(requestableCategories.length)];
            addStandaloneNewAssetRequest(pickEmployee(staff), category, status);
        }

        // ── Phase 9: whatever is left in the pool becomes plain inventory ──────────
        int freshAvailable = 45;
        int damagedStandalone = 17;
        for (int i = 0; i < freshAvailable && !pool.isEmpty(); i++) {
            finalizeAsset(pool.poll(), AssetStatus.AVAILABLE);
        }
        for (int i = 0; i < damagedStandalone && !pool.isEmpty(); i++) {
            finalizeAsset(pool.poll(), AssetStatus.DAMAGED);
        }
        while (!pool.isEmpty()) {
            finalizeAsset(pool.poll(), AssetStatus.RETIRED);
        }

        System.out.println("=====================================");
        System.out.println("Demo Database Seeded Successfully");
        System.out.println("Employees   : " + employeeRepository.count());
        System.out.println("Assets      : " + assetRepository.count());
        System.out.println("Requests    : " + requestRepository.count());
        System.out.println("Assignments : " + assignmentRepository.count());
        System.out.println("=====================================");
    }

    // ==========================================================
    // Employees
    // ==========================================================

    private List<Employee> seedEmployees() {

        List<Employee> employees = new ArrayList<>();
        String password = passwordEncoder.encode(DEMO_PASSWORD);

        Employee admin = employeeRepository.findByEmail("admin@itasset.com").orElse(null);

        if (admin == null) {
            admin = Employee.builder()
                    .employeeCode("ADMIN001")
                    .firstName("System")
                    .lastName("Administrator")
                    .email("admin@itasset.com")
                    .phone("9999999999")
                    .department("IT")
                    .designation("System Administrator")
                    .joiningDate(LocalDate.now().minusYears(5))
                    .role(Role.ADMIN)
                    .status(EmployeeStatus.ACTIVE)
                    .password(password)
                    .build();
            admin = employeeRepository.save(admin);
        }
        employees.add(admin);

        String[] managerNames = {
                "Rahul Sharma", "Priya Nair", "Vikram Singh", "Ananya Gupta",
                "Rohit Verma", "Sneha Reddy", "Karan Mehta", "Neha Joshi",
        };
        String[] departments = {
                "IT", "HR", "Finance", "Sales", "Operations", "Procurement", "Security", "Marketing",
        };

        List<Employee> managers = new ArrayList<>();
        for (int i = 0; i < managerNames.length; i++) {
            String[] name = managerNames[i].split(" ");

            Employee manager = Employee.builder()
                    .employeeCode(String.format("MGR%03d", i + 1))
                    .firstName(name[0])
                    .lastName(name[1])
                    .email(name[0].toLowerCase() + "@itasset.com")
                    .phone("90000000" + (10 + i))
                    .department(departments[i])
                    .designation("Manager")
                    .joiningDate(LocalDate.now().minusYears(3).minusMonths(i))
                    .role(Role.MANAGER)
                    .status(EmployeeStatus.ACTIVE)
                    .manager(admin)
                    .password(password)
                    .build();

            manager = employeeRepository.save(manager);
            managers.add(manager);
            employees.add(manager);
        }

        String[] firstNames = {
                "Amit", "Ramesh", "Suresh", "Pooja", "Deepak", "Kavya", "Akash", "Divya", "Arjun", "Varun",
                "Harish", "Nikhil", "Kiran", "Sanjay", "Abhishek", "Meghana", "Ritika", "Shweta", "Ajay", "Manoj",
                "Ankit", "Prakash", "Siddharth", "Ashwin", "Vivek", "Lakshmi", "Keerthi", "Bhavana", "Tejas", "Ganesh",
                "Harsha", "Yash", "Naveen", "Girish", "Krishna", "Tarun", "Anil", "Sunil", "Madhu", "Sanjana",
                "Monika", "Ritu", "Rakesh", "Swati", "Farhan",
        };
        String[] lastNames = {
                "Kumar", "Sharma", "Reddy", "Patel", "Singh", "Gupta", "Joshi", "Mehta", "Nair", "Shetty",
                "Verma", "Mishra", "Das", "Bhat", "Iyer", "Kulkarni", "Jain", "Yadav", "Saxena", "Rao",
        };
        String[] designations = {
                "Software Engineer", "Senior Software Engineer", "Business Analyst",
                "QA Engineer", "Associate Consultant", "Operations Executive",
        };

        for (int i = 0; i < firstNames.length; i++) {
            String first = firstNames[i];
            String last = lastNames[random.nextInt(lastNames.length)];
            Employee reportingManager = managers.get(random.nextInt(managers.size()));

            Employee employee = Employee.builder()
                    .employeeCode(String.format("EMP%03d", i + 1))
                    .firstName(first)
                    .lastName(last)
                    .email(first.toLowerCase() + (i + 1) + "@itasset.com")
                    .phone("98" + String.format("%08d", i + 1000))
                    .department(reportingManager.getDepartment())
                    .manager(reportingManager)
                    .joiningDate(LocalDate.now().minusDays(random.nextInt(1200)))
                    .designation(designations[random.nextInt(designations.length)])
                    .role(Role.EMPLOYEE)
                    .status(EmployeeStatus.ACTIVE)
                    .password(password)
                    .build();

            employee = employeeRepository.save(employee);
            employees.add(employee);
        }

        System.out.println("Seeded Employees : " + employees.size());
        return employees;
    }

    // ==========================================================
    // Assets
    // ==========================================================

    private List<Asset> seedAssetPool(int count) {

        List<Asset> assets = new ArrayList<>();

        String[] brands = {"Dell", "HP", "Lenovo", "Apple", "Logitech", "Samsung", "Cisco", "Microsoft"};

        AssetCategory[] categories = {
                AssetCategory.LAPTOP, AssetCategory.MONITOR, AssetCategory.KEYBOARD, AssetCategory.MOUSE,
                AssetCategory.DOCKING_STATION, AssetCategory.HEADSET, AssetCategory.MOBILE_PHONE,
                AssetCategory.TABLET, AssetCategory.SOFTWARE_LICENSE, AssetCategory.PRINTER,
        };

        String[] locations = {"Bangalore", "Hyderabad", "Chennai", "Mumbai", "Pune"};

        for (int i = 1; i <= count; i++) {

            AssetCategory category = categories[random.nextInt(categories.length)];
            LocalDate purchaseDate = LocalDate.now().minusDays(random.nextInt(1500));

            Asset asset = Asset.builder()
                    .assetCode(String.format("AST%04d", i))
                    .assetName(category.name().replace("_", " "))
                    .category(category)
                    .brand(brands[random.nextInt(brands.length)])
                    .model("Model-" + (100 + random.nextInt(900)))
                    .serialNumber("SN" + UUID.randomUUID().toString().substring(0, 10).toUpperCase())
                    .purchaseDate(purchaseDate)
                    .warrantyExpiry(purchaseDate.plusYears(3))
                    .status(AssetStatus.AVAILABLE)
                    .location(locations[random.nextInt(locations.length)])
                    .assetCondition("Good")
                    .build();

            assets.add(assetRepository.save(asset));
        }

        Collections.shuffle(assets, random);

        System.out.println("Seeded Assets : " + assets.size());
        return assets;
    }

    private Asset pickAsset(Deque<Asset> pool) {
        Asset asset = pool.poll();
        if (asset == null) {
            throw new IllegalStateException("Asset pool exhausted — increase seedAssetPool(count) or reduce phase sizes.");
        }
        return asset;
    }

    private void finalizeAsset(Asset asset, AssetStatus status) {
        asset.setStatus(status);
        asset.setAssetCondition(switch (status) {
            case DAMAGED -> "Damaged";
            case RETIRED -> "Decommissioned";
            case UNDER_REPAIR -> "Needs Service";
            default -> "Good";
        });
        assetRepository.save(asset);
    }

    // ==========================================================
    // Employee selection
    // ==========================================================

    private Employee pickEmployee(List<Employee> staff) {
        return staff.get(random.nextInt(staff.size()));
    }

    /** Picks an employee who does not already hold an active asset in this category. */
    private Employee pickEmployeeForCategory(List<Employee> staff, AssetCategory category) {
        for (int attempt = 0; attempt < 25; attempt++) {
            Employee candidate = pickEmployee(staff);
            Set<AssetCategory> owned = employeeHoldings.computeIfAbsent(candidate.getEmployeeId(), k -> new HashSet<>());
            if (!owned.contains(category)) {
                return candidate;
            }
        }
        return pickEmployee(staff);
    }

    private void recordHolding(Employee employee, AssetCategory category) {
        employeeHoldings.computeIfAbsent(employee.getEmployeeId(), k -> new HashSet<>()).add(category);
    }

    private void releaseHolding(Employee employee, AssetCategory category) {
        Set<AssetCategory> owned = employeeHoldings.get(employee.getEmployeeId());
        if (owned != null) owned.remove(category);
    }

    // ==========================================================
    // Request helper — mirrors the real approval workflow
    // ==========================================================

    private Request buildRequest(
            Employee employee,
            Asset asset,
            AssetCategory requestedCategory,
            RequestType type,
            RequestStatus status,
            String reason,
            LocalDateTime createdAt,
            int daysToUpdate) {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime updatedAt = clamp(createdAt.plusDays(daysToUpdate), now);

        boolean pastManagerStage = status != RequestStatus.PENDING_MANAGER;
        Employee approver = pastManagerStage ? employee.getManager() : null;
        LocalDateTime approvedAt = pastManagerStage
                ? clamp(createdAt.plusHours(4 + random.nextInt(20)), now)
                : null;

        String managerComments = switch (status) {
            case PENDING_MANAGER -> null;
            case REJECTED -> "Rejected due to business policy.";
            default -> "Reviewed and approved by manager.";
        };

        Request request = Request.builder()
                .employee(employee)
                .asset(asset)
                .requestedCategory(requestedCategory)
                .requestType(type)
                .status(status)
                .priority(Priority.values()[random.nextInt(Priority.values().length)])
                .reason(reason)
                .managerComments(managerComments)
                .approvedByManager(approver)
                .approvedAt(approvedAt)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();

        return requestRepository.save(request);
    }

    private LocalDateTime clamp(LocalDateTime value, LocalDateTime ceiling) {
        return value.isAfter(ceiling) ? ceiling : value;
    }

    // ==========================================================
    // Scenario builders
    // ==========================================================

    private static final String[] NEW_ASSET_REASONS = {
            "Need a laptop for project work.",
            "Requesting a new monitor for a dual-display setup.",
            "Need a mobile phone for on-call duties.",
            "Require a docking station for the new workstation.",
            "Need a headset for client calls.",
    };
    private static final String[] REPAIR_REASONS = {
            "Laptop performance is very slow and needs servicing.",
            "Keyboard keys are not responding correctly.",
            "Monitor display is flickering.",
            "Device is overheating frequently.",
            "Headset microphone is not working.",
    };
    private static final String[] RETURN_REASONS = {
            "Returning asset after project completion.",
            "No longer required after role change.",
            "Employee is relocating to another department.",
            "Upgrading to a newer device, returning the old one.",
            "End of assignment period.",
    };
    private static final String[] REPLACEMENT_REASONS = {
            "Current device has a hardware fault beyond repair.",
            "Screen is cracked and needs replacement.",
            "Battery no longer holds charge.",
            "Device was damaged accidentally.",
            "Persistent hardware failure after multiple repairs.",
    };

    private String randomOf(String[] options) {
        return options[random.nextInt(options.length)];
    }

    /** Employee gets a brand-new asset: COMPLETED NEW_ASSET request + ACTIVE assignment. */
    private Holding createGenesisHolding(Asset asset, Employee preferredEmployee) {

        LocalDateTime createdAt = LocalDateTime.now().minusDays(60 + random.nextInt(440));

        Request request = buildRequest(
                preferredEmployee, asset, asset.getCategory(),
                RequestType.NEW_ASSET, RequestStatus.COMPLETED,
                randomOf(NEW_ASSET_REASONS), createdAt, 1 + random.nextInt(3));

        LocalDate assignedDate = request.getUpdatedAt().toLocalDate();

        AssetAssignment assignment = AssetAssignment.builder()
                .employee(preferredEmployee)
                .asset(asset)
                .request(request)
                .assignedDate(assignedDate)
                .expectedReturnDate(assignedDate.plusMonths(12))
                .status(AssignmentStatus.ACTIVE)
                .assignedBy(ASSIGNED_BY)
                .comments("Asset currently assigned.")
                .build();
        assignment = assignmentRepository.save(assignment);

        finalizeAsset(asset, AssetStatus.ASSIGNED);
        recordHolding(preferredEmployee, asset.getCategory());

        return new Holding(preferredEmployee, asset, assignment);
    }

    private void seedHistoricalReturn(Asset asset, Employee employee) {

        LocalDateTime createdAt = LocalDateTime.now().minusDays(200 + random.nextInt(400));

        Request genesisRequest = buildRequest(
                employee, asset, asset.getCategory(),
                RequestType.NEW_ASSET, RequestStatus.COMPLETED,
                randomOf(NEW_ASSET_REASONS), createdAt, 1 + random.nextInt(3));

        LocalDate assignedDate = genesisRequest.getUpdatedAt().toLocalDate();
        LocalDate expectedReturn = assignedDate.plusMonths(12);

        AssetAssignment assignment = AssetAssignment.builder()
                .employee(employee)
                .asset(asset)
                .request(genesisRequest)
                .assignedDate(assignedDate)
                .expectedReturnDate(expectedReturn)
                .status(AssignmentStatus.ACTIVE)
                .assignedBy(ASSIGNED_BY)
                .comments("Asset currently assigned.")
                .build();
        assignment = assignmentRepository.save(assignment);

        LocalDateTime returnCreatedAt = clamp(
                genesisRequest.getUpdatedAt().plusDays(30 + random.nextInt(240)),
                LocalDateTime.now());

        Request returnRequest = buildRequest(
                employee, asset, null,
                RequestType.RETURN, RequestStatus.COMPLETED,
                randomOf(RETURN_REASONS), returnCreatedAt, 1 + random.nextInt(3));

        assignment.setStatus(AssignmentStatus.RETURNED);
        assignment.setReturnedDate(returnRequest.getUpdatedAt().toLocalDate());
        assignment.setComments("Asset returned successfully.");
        assignmentRepository.save(assignment);

        finalizeAsset(asset, AssetStatus.AVAILABLE);
    }

    private void convertToUnderRepair(Holding holding) {

        LocalDateTime createdAt = clamp(
                holding.assignment().getAssignedDate().atStartOfDay().plusDays(10 + random.nextInt(180)),
                LocalDateTime.now());

        buildRequest(
                holding.employee(), holding.asset(), null,
                RequestType.REPAIR, RequestStatus.IN_PROGRESS,
                randomOf(REPAIR_REASONS), createdAt, 0);

        finalizeAsset(holding.asset(), AssetStatus.UNDER_REPAIR);
    }

    private void addRepairVariety(Holding holding, RequestStatus status) {

        LocalDateTime createdAt = clamp(
                holding.assignment().getAssignedDate().atStartOfDay().plusDays(10 + random.nextInt(180)),
                LocalDateTime.now());

        buildRequest(
                holding.employee(), holding.asset(), null,
                RequestType.REPAIR, status,
                randomOf(REPAIR_REASONS), createdAt, 1 + random.nextInt(4));

        // COMPLETED means the repair cycle already finished — asset is back with the employee.
        // Every other status means repair hasn't started yet — asset stays exactly as it is.
        finalizeAsset(holding.asset(), AssetStatus.ASSIGNED);
    }

    private void addReturnVariety(Holding holding, RequestStatus status) {

        LocalDateTime createdAt = clamp(
                holding.assignment().getAssignedDate().atStartOfDay().plusDays(10 + random.nextInt(180)),
                LocalDateTime.now());

        buildRequest(
                holding.employee(), holding.asset(), null,
                RequestType.RETURN, status,
                randomOf(RETURN_REASONS), createdAt, 1 + random.nextInt(4));

        // Not COMPLETED here by construction (completed returns are handled by
        // seedHistoricalReturn), so the assignment stays ACTIVE and the asset ASSIGNED.
    }

    private void completeReplacement(Holding oldHolding, Asset newAsset) {

        LocalDateTime createdAt = clamp(
                oldHolding.assignment().getAssignedDate().atStartOfDay().plusDays(15 + random.nextInt(150)),
                LocalDateTime.now());

        Request request = buildRequest(
                oldHolding.employee(), oldHolding.asset(), null,
                RequestType.REPLACEMENT, RequestStatus.COMPLETED,
                randomOf(REPLACEMENT_REASONS), createdAt, 1 + random.nextInt(3));

        AssetAssignment oldAssignment = oldHolding.assignment();
        oldAssignment.setStatus(AssignmentStatus.RETURNED);
        oldAssignment.setReturnedDate(request.getUpdatedAt().toLocalDate());
        oldAssignment.setComments("Replaced with a new asset.");
        assignmentRepository.save(oldAssignment);

        finalizeAsset(oldHolding.asset(), AssetStatus.DAMAGED);
        releaseHolding(oldHolding.employee(), oldHolding.asset().getCategory());

        LocalDate assignedDate = request.getUpdatedAt().toLocalDate();
        AssetAssignment newAssignment = AssetAssignment.builder()
                .employee(oldHolding.employee())
                .asset(newAsset)
                .request(request)
                .assignedDate(assignedDate)
                .expectedReturnDate(assignedDate.plusMonths(12))
                .status(AssignmentStatus.ACTIVE)
                .assignedBy(ASSIGNED_BY)
                .comments("Replacement asset assigned.")
                .build();
        assignmentRepository.save(newAssignment);

        finalizeAsset(newAsset, AssetStatus.ASSIGNED);
        recordHolding(oldHolding.employee(), newAsset.getCategory());
    }

    private void addReplacementVariety(Holding holding, RequestStatus status) {

        LocalDateTime createdAt = clamp(
                holding.assignment().getAssignedDate().atStartOfDay().plusDays(15 + random.nextInt(150)),
                LocalDateTime.now());

        buildRequest(
                holding.employee(), holding.asset(), null,
                RequestType.REPLACEMENT, status,
                randomOf(REPLACEMENT_REASONS), createdAt, 1 + random.nextInt(4));

        // Not COMPLETED by construction — the old assignment/asset are untouched.
    }

    private void addStandaloneNewAssetRequest(Employee employee, AssetCategory category, RequestStatus status) {

        LocalDateTime createdAt = LocalDateTime.now().minusDays(random.nextInt(60));

        buildRequest(
                employee, null, category,
                RequestType.NEW_ASSET, status,
                randomOf(NEW_ASSET_REASONS), createdAt, random.nextInt(3));
    }
}
