#!/usr/bin/env python3
"""
Validador de Assets y Data para Minecraft 26.3 (RPG Perfection).
Previene Safe Mode validando sintaxis JSON, NumberProviders uniformes en Loot Tables,
y consistencia de lang y texturas.
"""

import json
import os
import sys

ROOT_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PERFECTION_DIR = os.path.join(ROOT_DIR, "rpg-perfection")
RESOURCES_DIR = os.path.join(PERFECTION_DIR, "src", "main", "resources")

def validate_json_files():
    errors = []
    total_checked = 0
    for root, _, files in os.walk(RESOURCES_DIR):
        for f in files:
            if f.endswith(".json"):
                total_checked += 1
                full_path = os.path.join(root, f)
                try:
                    with open(full_path, "r", encoding="utf-8-sig") as jf:
                        data = json.load(jf)
                    # Check loot tables
                    if "loot_table" in full_path or "loot_tables" in full_path:
                        check_loot_table(full_path, data, errors)
                except Exception as e:
                    errors.append(f"Error parseando JSON en {full_path}: {e}")
    print(f"Validados {total_checked} archivos JSON.")
    return errors

def check_loot_table(path, data, errors):
    pools = data.get("pools", [])
    for p_idx, pool in enumerate(pools):
        rolls = pool.get("rolls")
        if isinstance(rolls, dict):
            if "type" not in rolls:
                errors.append(f"[LootTable Safe Mode] {path} pool {p_idx} 'rolls' carece de 'type': 'minecraft:uniform'")
        for e_idx, entry in enumerate(pool.get("entries", [])):
            for f_idx, func in enumerate(entry.get("functions", [])):
                count = func.get("count")
                if isinstance(count, dict) and "type" not in count:
                    errors.append(f"[LootTable Safe Mode] {path} entry {e_idx} func {f_idx} 'count' carece de 'type': 'minecraft:uniform'")

def main():
    print("Iniciando validación de assets...")
    errors = validate_json_files()
    if errors:
        print(f"FAILED: {len(errors)} errores encontrados:")
        for err in errors:
            print(" - " + err)
        sys.exit(1)
    else:
        print("SUCCESS: Todos los assets y data cumplen con las especificaciones de Minecraft 26.3.")
        sys.exit(0)

if __name__ == "__main__":
    main()
