$ErrorActionPreference = 'Stop'

Push-Location $PSScriptRoot

try {
    New-Item -ItemType Directory -Force -Path out | Out-Null

    $fuentes = Get-ChildItem src,test -Recurse -Filter *.java |
        Select-Object -ExpandProperty FullName

    & javac -encoding UTF-8 -d out $fuentes

    if ($LASTEXITCODE -ne 0) {
        throw 'Fallo la compilacion'
    }

    $pruebas = @(
        'PruebasHito1'
        'PruebasBloque1'
        'PruebasTransform'
        'PruebasHito2Validaciones'
    )

    foreach ($prueba in $pruebas) {
        Write-Host "`nEjecutando $prueba..." -ForegroundColor Cyan

        & java -Xmx1g -cp out $prueba

        if ($LASTEXITCODE -ne 0) {
            throw "Fallo $prueba"
        }
    }

    Write-Host "`nTodas las pruebas finalizaron correctamente." `
        -ForegroundColor Green
}
finally {
    Pop-Location
}