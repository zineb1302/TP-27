# =============================================================================
# Script de Test de Charge - TP27 Zineb
# Tests de concurrence sur les 3 instances du service de livres
# =============================================================================

param(
    [int]$LivreId = 1,
    [int]$NombreRequetes = 50
)

$ErrorActionPreference = "Stop"

# Configuration des 3 instances du service
$PortsInstances = @(8081, 8083, 8084)

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "   TEST DE CHARGE - TP27 ZINEB" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Configuration:" -ForegroundColor Yellow
Write-Host "  - Livre ID    : $LivreId"
Write-Host "  - Requetes    : $NombreRequetes"
Write-Host "  - Instances   : $($PortsInstances -join ', ')"
Write-Host ""

# Repertoire temporaire pour les resultats
$repertoireTemp = Join-Path $env:TEMP "testcharge_zineb_$(Get-Date -Format 'yyyyMMdd_HHmmss')"
New-Item -ItemType Directory -Path $repertoireTemp -Force | Out-Null

$fichierSucces = Join-Path $repertoireTemp "succes.txt"
$fichierConflit = Join-Path $repertoireTemp "conflit.txt"
$fichierErreurs = Join-Path $repertoireTemp "erreurs.txt"

# Initialisation des fichiers de resultats
"" | Out-File -FilePath $fichierSucces -Encoding utf8
"" | Out-File -FilePath $fichierConflit -Encoding utf8
"" | Out-File -FilePath $fichierErreurs -Encoding utf8

$listeJobs = @()

Write-Host "Lancement de $NombreRequetes requetes paralleles..." -ForegroundColor Green
Write-Host ""

for ($i = 1; $i -le $NombreRequetes; $i++) {
    $portCible = $PortsInstances[($i - 1) % 3]
    $urlEmprunt = "http://localhost:${portCible}/api/books/${LivreId}/emprunter"
    
    $job = Start-Job -ScriptBlock {
        param($url, $port, $repTemp, $index)
        
        try {
            $fichierReponse = Join-Path $repTemp "reponse_$index.json"
            
            $reponse = Invoke-WebRequest -Uri $url -Method POST -UseBasicParsing -ErrorAction SilentlyContinue
            $codeStatus = $reponse.StatusCode
            $contenu = $reponse.Content
            
            $contenu | Out-File -FilePath $fichierReponse -Encoding utf8
            
            return @{
                Port = $port
                Status = $codeStatus
                Contenu = $contenu
                Type = "succes"
            }
        }
        catch {
            $codeStatus = $_.Exception.Response.StatusCode.value__
            $fichierReponse = Join-Path $repTemp "reponse_$index.json"
            
            try {
                $lecteur = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
                $contenu = $lecteur.ReadToEnd()
                $lecteur.Close()
                $contenu | Out-File -FilePath $fichierReponse -Encoding utf8
            }
            catch {
                $contenu = "Erreur lecture reponse"
            }
            
            if ($codeStatus -eq 409) {
                return @{
                    Port = $port
                    Status = $codeStatus
                    Contenu = $contenu
                    Type = "conflit"
                }
            }
            else {
                return @{
                    Port = $port
                    Status = $codeStatus
                    Contenu = $contenu
                    Type = "erreur"
                }
            }
        }
    } -ArgumentList $urlEmprunt, $portCible, $repertoireTemp, $i
    
    $listeJobs += $job
}

# Attente et collecte des resultats
$resultats = $listeJobs | Wait-Job | Receive-Job
$listeJobs | Remove-Job

$compteurSucces = 0
$compteurConflit = 0
$compteurErreurs = 0

foreach ($resultat in $resultats) {
    if ($resultat.Type -eq "succes") {
        "$($resultat.Port) $($resultat.Status) $($resultat.Contenu)" | Add-Content -Path $fichierSucces
        $compteurSucces++
    }
    elseif ($resultat.Type -eq "conflit") {
        "$($resultat.Port) $($resultat.Status) $($resultat.Contenu)" | Add-Content -Path $fichierConflit
        $compteurConflit++
    }
    else {
        "$($resultat.Port) $($resultat.Status) $($resultat.Contenu)" | Add-Content -Path $fichierErreurs
        $compteurErreurs++
    }
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "   RESULTATS DU TEST" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "  Succes (200)     : $compteurSucces" -ForegroundColor Green
Write-Host "  Conflit (409)    : $compteurConflit" -ForegroundColor Yellow
Write-Host "  Erreurs (autres) : $compteurErreurs" -ForegroundColor Red
Write-Host ""
Write-Host "Fichiers de details : $repertoireTemp" -ForegroundColor Gray
Write-Host "  - succes.txt   : emprunts reussis"
Write-Host "  - conflit.txt  : stock epuise (comportement normal)"
Write-Host "  - erreurs.txt  : erreurs a analyser"
Write-Host ""
Write-Host "Test termine - TP27 Zineb" -ForegroundColor Cyan
