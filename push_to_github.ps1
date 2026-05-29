param(
    [switch]$Force = $false
)

Write-Host "Preparing to push Sanctuary to GitHub..." -ForegroundColor Cyan

# Check if git is installed
if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    Write-Host "Error: Git is not installed or not in PATH." -ForegroundColor Red
    exit 1
}

# Check if remote exists
$remote = git remote -v
if (-not $remote) {
    Write-Host "Adding remote origin..." -ForegroundColor Yellow
    git remote add origin https://github.com/meet252501/sanctuary-app.git
    git branch -M main
}

# Add and commit any pending changes
$gitStatus = git status --porcelain
if ($null -ne $gitStatus -and $gitStatus.Length -gt 0) {
    Write-Host "Found uncommitted changes. Committing..." -ForegroundColor Yellow
    git add .
    git commit -m "chore: final polish and prep for submission"
} else {
    Write-Host "Working directory is clean." -ForegroundColor Green
}

# Push to GitHub
Write-Host "Pushing to GitHub (https://github.com/meet252501/sanctuary-app.git)..." -ForegroundColor Cyan
Write-Host "IMPORTANT: If a GitHub login window pops up, please log in." -ForegroundColor Yellow
Write-Host "If it asks for a password in this terminal, use your GitHub Personal Access Token (not your account password)." -ForegroundColor Yellow

if ($Force) {
    git push -u origin main --force
} else {
    git push -u origin main
}

if ($LASTEXITCODE -eq 0) {
    Write-Host "Successfully pushed to GitHub!" -ForegroundColor Green
    Write-Host "View your repo: https://github.com/meet252501/sanctuary-app" -ForegroundColor Cyan
} else {
    Write-Host "Failed to push. Please check the error message above." -ForegroundColor Red
    Write-Host "If you need a Personal Access Token, go to: https://github.com/settings/tokens" -ForegroundColor Yellow
}
