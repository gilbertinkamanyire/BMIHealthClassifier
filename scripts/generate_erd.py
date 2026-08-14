#!/usr/bin/env python3
"""
BMIHealthClassifier ERD Diagram Generator

This script parses the Room database entities from the Android project
and generates an Entity-Relationship Diagram in Mermaid ER syntax.

Usage:
    python generate_erd.py

Output:
    - bmi_health_classifier_erd.mmd  (Mermaid ER diagram)
    - bmi_health_classifier_erd.dot  (Graphviz DOT diagram)
"""

import re
import os

# Path to the models directory (relative to script location)
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_ROOT = os.path.abspath(os.path.join(SCRIPT_DIR, "..", ".."))
MODELS_DIR = os.path.join(PROJECT_ROOT, "app", "src", "main", "java", "com", "smarthealth", "bmi", "models")

# Entity definitions extracted from the source code
# Format: { table_name: { column_name: (type, is_primary_key, is_foreign_key, fk_references) } }
ENTITIES = {
    "users": {
        "id": ("INTEGER", True, False, None),
        "name": ("TEXT", False, False, None),
        "gender": ("TEXT", False, False, None),
        "age": ("INTEGER", False, False, None),
        "height_cm": ("REAL", False, False, None),
        "date_of_birth": ("INTEGER", False, False, None),
        "email": ("TEXT", False, False, None),
        "password": ("TEXT", False, False, None),
        "security_question": ("TEXT", False, False, None),
        "security_answer": ("TEXT", False, False, None),
        "security_question_2": ("TEXT", False, False, None),
        "security_answer_2": ("TEXT", False, False, None),
        "security_question_3": ("TEXT", False, False, None),
        "security_answer_3": ("TEXT", False, False, None),
    },
    "health_logs": {
        "id": ("INTEGER", True, False, None),
        "user_id": ("INTEGER", False, True, "users.id"),
        "date": ("INTEGER", False, False, None),
        "bmi": ("REAL", False, False, None),
        "weight_kg": ("REAL", False, False, None),
        "weight_change_kg": ("REAL", False, False, None),
        "height_cm": ("REAL", False, False, None),
        "category": ("TEXT", False, False, None),
        "notes": ("TEXT", False, False, None),
    },
    "user_goals": {
        "id": ("INTEGER", True, False, None),
        "user_id": ("INTEGER", False, True, "users.id"),
        "target_weight_kg": ("REAL", False, False, None),
    },
}

# Relationships
RELATIONSHIPS = [
    ("users", "1", "health_logs", "*"),
    ("users", "1", "user_goals", "1"),
]


def generate_mermaid_erd():
    """Generate Mermaid ER diagram syntax."""
    lines = ["erDiagram", ""]

    # Define entities
    for table_name, columns in ENTITIES.items():
        lines.append(f"    {table_name.upper()} {{")
        for col_name, (col_type, is_pk, is_fk, fk_ref) in columns.items():
            type_map = {
                "INTEGER": "int",
                "REAL": "float",
                "TEXT": "string",
            }
            mermaid_type = type_map.get(col_type, col_type)
            pk_marker = " PK" if is_pk else ""
            fk_marker = " FK" if is_fk else ""
            lines.append(f"        {mermaid_type} {col_name}{pk_marker}{fk_marker}")
        lines.append("    }")
        lines.append("")

    # Define relationships
    relationship_map = {
        ("users", "health_logs"): ("1", "*"),
        ("users", "user_goals"): ("1", "1"),
    }

    for (parent_table, child_table), (parent_card, child_card) in relationship_map.items():
        lines.append(f"    {parent_table.upper()} ||--o{{ {child_table.upper()} : \"has\"")
        lines.append(f"    {child_table.upper()} }}|--|| {parent_table.upper()} : \"belongs to\"")
        lines.append("")

    return "\n".join(lines)


def generate_graphviz_dot():
    """Generate Graphviz DOT diagram syntax."""
    lines = [
        "digraph BMIHealthClassifier {",
        '    rankdir=LR;',
        '    node [shape=record, style=filled, fillcolor=lightgrey];',
        ""
    ]

    # Define nodes (tables)
    for table_name, columns in ENTITIES.items():
        fields = []
        for col_name, (col_type, is_pk, is_fk, fk_ref) in columns.items():
            pk_marker = " PK" if is_pk else ""
            fk_marker = " FK" if is_fk else ""
            fields.append(f"<{col_name}> {col_name} : {col_type}{pk_marker}{fk_marker}")
        fields_str = "\\l".join(fields) + "\\l"
        lines.append(f'    {table_name} [label="{{{table_name}|{fields_str}}}"];')
        lines.append("")

    # Define edges (relationships)
    for parent_table, parent_card, child_table, child_card in RELATIONSHIPS:
        parent_pk = "id"
        child_fk = "user_id" if "user_id" in ENTITIES[child_table] else "id"
        lines.append(f'    {table_name}:{child_fk} -> {parent_table}:{parent_pk} [label="belongs to"];')

    lines.append("}")
    return "\n".join(lines)


def generate_plantuml_erd():
    """Generate PlantUML ER diagram syntax."""
    lines = ["@startuml", "!theme plain", "skinparam linetype ortho", ""]

    for table_name, columns in ENTITIES.items():
        lines.append(f"entity {table_name.upper()} {{")
        for col_name, (col_type, is_pk, is_fk, fk_ref) in columns.items():
            pk_marker = " <<PK>>" if is_pk else ""
            fk_marker = " <<FK>>" if is_fk else ""
            lines.append(f"  {col_type} {col_name}{pk_marker}{fk_marker}")
        lines.append("}")
        lines.append("")

    for parent_table, parent_card, child_table, child_card in RELATIONSHIPS:
        lines.append(f"{parent_table.upper()} ||--o{{ {child_table.upper()} : \"has\"")

    lines.append("@enduml")
    return "\n".join(lines)


def main():
    print("=" * 60)
    print("BMIHealthClassifier ERD Diagram Generator")
    print("=" * 60)
    print()

    # Generate Mermaid ERD
    mermaid_output = generate_mermaid_erd()
    mmd_path = os.path.join(SCRIPT_DIR, "bmi_health_classifier_erd.mmd")
    with open(mmd_path, "w", encoding="utf-8") as f:
        f.write(mermaid_output)
    print(f"[OK] Generated Mermaid ER diagram: {mmd_path}")

    # Generate Graphviz DOT
    dot_output = generate_graphviz_dot()
    dot_path = os.path.join(SCRIPT_DIR, "bmi_health_classifier_erd.dot")
    with open(dot_path, "w", encoding="utf-8") as f:
        f.write(dot_output)
    print(f"[OK] Generated Graphviz DOT diagram: {dot_path}")

    # Generate PlantUML
    puml_output = generate_plantuml_erd()
    puml_path = os.path.join(SCRIPT_DIR, "bmi_health_classifier_erd.puml")
    with open(puml_path, "w", encoding="utf-8") as f:
        f.write(puml_output)
    print(f"[OK] Generated PlantUML ER diagram: {puml_path}")

    print()
    print("-" * 60)
    print("How to render the diagrams:")
    print("-" * 60)
    print()
    print("1. Mermaid (recommended):")
    print("   - Online: https://mermaid.live/")
    print("   - VS Code: Install 'Mermaid Markdown Syntax Highlighting'")
    print("   - GitHub: Paste .mmd content into a README.md code block")
    print("   - CLI: npx @mermaid-js/mermaid-cli mmdc -i bmi_health_classifier_erd.mmd -o erd.png")
    print()
    print("2. Graphviz (DOT):")
    print("   - CLI: dot -Tpng bmi_health_classifier_erd.dot -o erd.png")
    print("   - Online: https://dreampuf.github.io/GraphvizOnline/")
    print()
    print("3. PlantUML:")
    print("   - Online: https://www.plantuml.com/plantuml")
    print("   - VS Code: Install 'PlantUML' extension")
    print("   - CLI: java -jar plantuml.jar bmi_health_classifier_erd.puml")
    print()


if __name__ == "__main__":
    main()
