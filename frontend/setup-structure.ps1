# ============================
# Environment
# ============================

New-Item -ItemType Directory -Force -Path "src\environments"

New-Item -ItemType File -Force -Path "src\environments\environment.ts"
New-Item -ItemType File -Force -Path "src\environments\environment.development.ts"
New-Item -ItemType File -Force -Path "src\environments\environment.production.ts"

# ============================
# Assets
# ============================

$assetFolders = @(
"src\assets\images",
"src\assets\icons",
"src\assets\logo",
"src\assets\fonts",
"src\assets\animations",
"src\assets\styles\abstracts",
"src\assets\styles\base",
"src\assets\styles\components",
"src\assets\styles\layout",
"src\assets\styles\themes"
)

foreach ($folder in $assetFolders) {
    New-Item -ItemType Directory -Force -Path $folder
}

$scssFiles = @(
"src\assets\styles\abstracts\_variables.scss",
"src\assets\styles\abstracts\_colors.scss",
"src\assets\styles\abstracts\_mixins.scss",
"src\assets\styles\abstracts\_functions.scss",
"src\assets\styles\abstracts\_spacing.scss",
"src\assets\styles\abstracts\_typography.scss",

"src\assets\styles\base\_reset.scss",
"src\assets\styles\base\_global.scss",
"src\assets\styles\base\_utilities.scss",

"src\assets\styles\components\_buttons.scss",
"src\assets\styles\components\_cards.scss",
"src\assets\styles\components\_forms.scss",
"src\assets\styles\components\_tables.scss",
"src\assets\styles\components\_chips.scss",
"src\assets\styles\components\_dialogs.scss",

"src\assets\styles\layout\_header.scss",
"src\assets\styles\layout\_sidebar.scss",
"src\assets\styles\layout\_footer.scss",

"src\assets\styles\themes\light.scss",
"src\assets\styles\themes\dark.scss",

"src\assets\styles\main.scss"
)

foreach ($file in $scssFiles) {
    New-Item -ItemType File -Force -Path $file
}

# ============================
# App Structure
# ============================

$appFolders = @(
"src\app\core\config",
"src\app\core\constants",
"src\app\core\enums",
"src\app\core\guards",
"src\app\core\interceptors",
"src\app\core\models",
"src\app\core\services",
"src\app\core\utils",

"src\app\shared\components\breadcrumb",
"src\app\shared\components\data-table",
"src\app\shared\components\empty-state",
"src\app\shared\components\loading-spinner",
"src\app\shared\components\search-bar",
"src\app\shared\components\stat-card",
"src\app\shared\components\status-chip",

"src\app\shared\dialogs\confirmation-dialog",
"src\app\shared\dialogs\info-dialog",

"src\app\shared\directives",
"src\app\shared\pipes",
"src\app\shared\material",
"src\app\shared\interfaces",

"src\app\layouts\auth-layout",
"src\app\layouts\main-layout",

"src\app\features\auth\login",
"src\app\features\auth\forgot-password",
"src\app\features\auth\unauthorized",

"src\app\features\dashboard",

"src\app\features\employee\dashboard",
"src\app\features\employee\assets",
"src\app\features\employee\requests",
"src\app\features\employee\history",
"src\app\features\employee\profile",

"src\app\features\manager\dashboard",
"src\app\features\manager\approvals",
"src\app\features\manager\team",
"src\app\features\manager\history",

"src\app\features\admin\dashboard",
"src\app\features\admin\employees",
"src\app\features\admin\assets",
"src\app\features\admin\assignments",
"src\app\features\admin\maintenance",
"src\app\features\admin\requests",
"src\app\features\admin\reports",
"src\app\features\admin\settings",

"src\app\features\history"
)

foreach ($folder in $appFolders) {
    New-Item -ItemType Directory -Force -Path $folder
}

# ============================
# Constants
# ============================

$constantFiles = @(
"src\app\core\constants\api.constants.ts",
"src\app\core\constants\app.constants.ts",
"src\app\core\constants\route.constants.ts",
"src\app\core\constants\storage.constants.ts",
"src\app\core\constants\role.constants.ts"
)

foreach ($file in $constantFiles) {
    New-Item -ItemType File -Force -Path $file
}

Write-Host ""
Write-Host "======================================="
Write-Host "Frontend structure created successfully!"
Write-Host "======================================="
