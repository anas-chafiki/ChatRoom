# Script PowerShell pour télécharger et installer le driver MySQL
Write-Host "Téléchargement du driver MySQL..." -ForegroundColor Green

# Créer le dossier lib s'il n'existe pas
if (-not (Test-Path "lib")) {
    New-Item -ItemType Directory -Path "lib"
    Write-Host "Dossier lib créé" -ForegroundColor Yellow
}

# URL du driver MySQL (version 8.0.33)
$url = "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar"
$outputPath = "lib\mysql-connector-j-8.0.33.jar"

try {
    # Télécharger le fichier
    Write-Host "Téléchargement depuis: $url" -ForegroundColor Cyan
    Invoke-WebRequest -Uri $url -OutFile $outputPath
    
    if (Test-Path $outputPath) {
        Write-Host "✓ Driver MySQL téléchargé avec succès!" -ForegroundColor Green
        Write-Host "Emplacement: $outputPath" -ForegroundColor Green
        Write-Host ""
        Write-Host "ÉTAPES SUIVANTES:" -ForegroundColor Yellow
        Write-Host "1. Ouvrez IntelliJ IDEA" -ForegroundColor White
        Write-Host "2. Clic droit sur lib/mysql-connector-j-8.0.33.jar" -ForegroundColor White
        Write-Host "3. Sélectionnez 'Add as Library...'" -ForegroundColor White
        Write-Host "4. Cliquez sur OK" -ForegroundColor White
        Write-Host ""
        Write-Host "OU" -ForegroundColor Yellow
        Write-Host "File → Project Structure → Libraries → + → Java → Sélectionnez le fichier JAR" -ForegroundColor White
    } else {
        Write-Host "✗ Erreur lors du téléchargement" -ForegroundColor Red
    }
} catch {
    Write-Host "✗ Erreur: $_" -ForegroundColor Red
    Write-Host ""
    Write-Host "Téléchargement manuel requis:" -ForegroundColor Yellow
    Write-Host "1. Allez sur: https://dev.mysql.com/downloads/connector/j/" -ForegroundColor White
    Write-Host "2. Téléchargez mysql-connector-j-8.0.33.jar" -ForegroundColor White
    Write-Host "3. Copiez-le dans le dossier lib/" -ForegroundColor White
}

