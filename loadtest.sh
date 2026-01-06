#!/usr/bin/env bash
# =============================================================================
# Script de Test de Charge - TP27 Zineb
# Tests de concurrence sur les 3 instances du service de livres
# =============================================================================

set -euo pipefail

LIVRE_ID="${1:-1}"
NOMBRE_REQUETES="${2:-50}"

# Configuration des 3 instances
PORTS_INSTANCES=(8081 8083 8084)

echo "============================================"
echo "   TEST DE CHARGE - TP27 ZINEB"
echo "============================================"
echo ""
echo "Configuration:"
echo "  - Livre ID    : $LIVRE_ID"
echo "  - Requetes    : $NOMBRE_REQUETES"
echo "  - Instances   : ${PORTS_INSTANCES[*]}"
echo ""

# Repertoire temporaire pour les resultats
repertoire_temp="$(mktemp -d)"
fichier_succes="$repertoire_temp/succes.txt"
fichier_conflit="$repertoire_temp/conflit.txt"
fichier_erreurs="$repertoire_temp/erreurs.txt"

touch "$fichier_succes" "$fichier_conflit" "$fichier_erreurs"

# Fonction d'execution d'une requete
executer_requete() {
  local index="$1"
  local port="${PORTS_INSTANCES[$((index % 3))]}"
  local url="http://localhost:${port}/api/books/${LIVRE_ID}/emprunter"

  local fichier_reponse="$repertoire_temp/reponse_$index.json"
  local code_status
  code_status="$(curl -s -o "$fichier_reponse" -w "%{http_code}" -X POST "$url" || true)"

  if [[ "$code_status" == "200" ]]; then
    echo "$port $code_status $(cat "$fichier_reponse")" >> "$fichier_succes"
  elif [[ "$code_status" == "409" ]]; then
    echo "$port $code_status $(cat "$fichier_reponse")" >> "$fichier_conflit"
  else
    echo "$port $code_status $(cat "$fichier_reponse" 2>/dev/null || echo 'erreur lecture')" >> "$fichier_erreurs"
  fi
}

echo "Lancement de $NOMBRE_REQUETES requetes paralleles..."
echo ""

# Lancement des requetes en parallele
liste_pids=()
for i in $(seq 1 "$NOMBRE_REQUETES"); do
  executer_requete "$i" &
  liste_pids+=($!)
done

# Attente de toutes les requetes
for pid in "${liste_pids[@]}"; do
  wait "$pid"
done

echo ""
echo "============================================"
echo "   RESULTATS DU TEST"
echo "============================================"
echo ""
echo "  Succes (200)     : $(wc -l < "$fichier_succes")"
echo "  Conflit (409)    : $(wc -l < "$fichier_conflit")"
echo "  Erreurs (autres) : $(wc -l < "$fichier_erreurs")"
echo ""
echo "Fichiers de details : $repertoire_temp"
echo "  - succes.txt   : emprunts reussis"
echo "  - conflit.txt  : stock epuise (comportement normal)"
echo "  - erreurs.txt  : erreurs a analyser"
echo ""
echo "Test termine - TP27 Zineb"
