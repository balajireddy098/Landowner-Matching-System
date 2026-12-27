import csv
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

with open(ROOT / "data" / "land_records.csv",
          encoding="utf-8") as file:
    records = list(csv.DictReader(file))


def sql_value(value):
    return "'" + value.replace("'", "''") + "'"


with open(ROOT / "database" / "seed_data.sql",
          "w", encoding="utf-8") as file:

    file.write("USE landowner_db;\n")
    file.write("START TRANSACTION;\n")

    for record in records:

        values = [
            record["record_id"],
            record["owner_name"],
            record["father_name"],
            record["village"]
        ]

        values = ", ".join(
            sql_value(value) for value in values
        )

        file.write(
            "INSERT INTO land_records "
            "(record_id, owner_name, father_name, village) "
            f"VALUES ({values});\n"
        )

    file.write("COMMIT;\n")

print("SQL seed file generated successfully")
print("Total records:", len(records))