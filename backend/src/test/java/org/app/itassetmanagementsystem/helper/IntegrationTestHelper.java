package org.app.itassetmanagementsystem.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.app.itassetmanagementsystem.builder.ReturnRequestBuilder;
import org.app.itassetmanagementsystem.dto.request.ManagerDecisionRequestDTO;
import org.app.itassetmanagementsystem.dto.request.NewAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.app.itassetmanagementsystem.config.TestTokenProvider;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.AssignReplacementRequestDTO;
import java.time.LocalDate;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.builder.NewAssetRequestBuilder;
import org.app.itassetmanagementsystem.config.TestDataFactory;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Component
public class IntegrationTestHelper {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestDataFactory testDataFactory;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private AssetAssignmentRepository assignmentRepository;

    @Autowired
    private TestTokenProvider tokenProvider;

    // ==========================================================
    // JSON
    // ==========================================================

    public String toJson(Object object) throws Exception {

        return objectMapper.writeValueAsString(object);
    }

    // ==========================================================
    // Latest Database Objects
    // ==========================================================

    public Request latestRequest() {

        return requestRepository
                .findTopByOrderByRequestIdDesc()
                .orElseThrow();
    }

    public AssetAssignment latestAssignment() {

        return assignmentRepository
                .findTopByOrderByAssignmentIdDesc()
                .orElseThrow();
    }

    // ==========================================================
    // Raise Requests
    // ==========================================================

    public Request raiseNewAssetRequest(
            NewAssetRequestDTO dto)
            throws Exception {

        mockMvc.perform(post("/requests/new-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + tokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(dto)))

                .andExpect(status().isCreated());

        return latestRequest();
    }

    public Request raiseRepairRequest(
            RepairRequestDTO dto)
            throws Exception {

        mockMvc.perform(post("/requests/repair")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + tokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(dto)))

                .andExpect(status().isCreated());

        return latestRequest();
    }

    public Request raiseReplacementRequest(
            ReplacementRequestDTO dto)
            throws Exception {

        mockMvc.perform(post("/requests/replacement")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + tokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(dto)))

                .andExpect(status().isCreated());

        return latestRequest();
    }

    public Request raiseReturnRequest(
            ReturnRequestDTO dto)
            throws Exception {

        mockMvc.perform(post("/requests/return")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + tokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(dto)))

                .andExpect(status().isCreated());

        return latestRequest();
    }

    public Request raiseReturnRequest(Employee employee) throws Exception {

        AssetAssignment assignment =
                completeNewAssetWorkflow(employee);

        ReturnRequestDTO dto =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        assignment.getAsset().getId());

        return raiseReturnRequest(dto);
    }

    // ==========================================================
    // Manager Actions
    // ==========================================================

    public Request approveRequest(
            Employee manager,
            Request request)
            throws Exception {

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isOk());

        return requestRepository
                .findById(request.getRequestId())
                .orElseThrow();
    }

    public Request rejectRequest(
            Employee manager,
            Request request)
            throws Exception {

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Rejected");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isOk());

        return requestRepository
                .findById(request.getRequestId())
                .orElseThrow();
    }
    // ==========================================================
// Admin Actions
// ==========================================================

    public AssetAssignment assignAsset(
            Request request,
            Employee employee,
            Long assetId)
            throws Exception {

        AssignAssetRequestDTO dto =
                new AssignAssetRequestDTO();

        dto.setRequestId(
                request.getRequestId());

        dto.setEmployeeId(
                employee.getEmployeeId());

        dto.setAssetId(assetId);

        dto.setAssignedBy("Admin");

        dto.setComments("Initial Assignment");

        dto.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(
                        post("/admin/assign-asset")

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getAdminToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isCreated());

        return latestAssignment();
    }
    public AssetAssignment assignReplacement(
            Request request,
            Long replacementAssetId)
            throws Exception {

        AssignReplacementRequestDTO dto =
                new AssignReplacementRequestDTO();

        dto.setReplacementAssetId(
                replacementAssetId);

        dto.setAssignedBy("Admin");

        dto.setComments("Replacement Assigned");

        mockMvc.perform(
                        put("/admin/replacement/{requestId}",
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getAdminToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isOk());

        return latestAssignment();
    }

    public Request approveReturn(
            Request request)
            throws Exception {

        mockMvc.perform(
                        put("/admin/return/{requestId}",
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getAdminToken()))

                .andExpect(status().isOk());

        return requestRepository
                .findById(
                        request.getRequestId())
                .orElseThrow();
    }

    public void completeReturn(Request request)
            throws Exception {

        mockMvc.perform(
                        put("/admin/return/complete/{requestId}",
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getAdminToken()))

                .andExpect(status().isOk());
    }

    public void startRepair(
            Request request)
            throws Exception {

        mockMvc.perform(
                        put("/admin/repair/start/{requestId}",
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getAdminToken()))

                .andExpect(status().isOk());
    }

    public void completeRepair(
            Request request)
            throws Exception {

        mockMvc.perform(
                        put("/admin/repair/complete/{requestId}",
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getAdminToken()))

                .andExpect(status().isOk());
    }
    public AssetAssignment completeNewAssetWorkflow(Employee employee) throws Exception {

        Asset asset = testDataFactory.createAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(
                        post("/requests/new-asset")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getEmployeeToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest = latestRequest();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        Employee manager = employee.getManager();

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Assigned");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(
                        post("/admin/assign-asset")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + tokenProvider.getAdminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(assign)))
                .andExpect(status().isCreated());

        return latestAssignment();
    }
}