#Imports and configuration
import csv
import random
from pathlib import Path
from itertools import combinations

random.seed(42)

DATA_DIR = Path(__file__).resolve().parent.parent / "data"
DATA_DIR.mkdir(exist_ok=True)

#Define sample names
names = [
    ("Venkata Rao", "Venkat Rao"),
    ("Srinivasa Rao", "Srinivas Rao"),
    ("Krishna Reddy", "Krishn Reddy"),
    ("Rama Krishna", "Ramakrishna"),
    ("Narayana Rao", "Narayan Rao"),
    ("Subba Rao", "Subbarao"),
    ("Lakshmi Narayana", "Laxmi Narayana"),
    ("Satya Narayana", "Satyanarayana"),
    ("Siva Kumar", "Shiva Kumar"),
    ("Ravi Kumar", "Ravikumar")
]

initials = ["K", "B", "P", "M", "G"]

fathers = [
    "Rama Rao",
    "Subba Rao",
    "Krishna Rao",
    "Narayana Rao",
    "Venkata Rao"
]

villages = [
    "Sample Village A",
    "Sample Village B",
    "Sample Village C",
    "Sample Village D",
    "Sample Village E"
]

#Generate 200 land records
records = []
owner_id = 0

for initial in initials:
    for name, alternate in names:
        owner_id += 1

        father = random.choice(fathers)
        village = random.choice(villages)

        variations = [
            (f"{initial}. {name}", "Original"),
            (f"{name} {initial}", "Word order"),
            (f"{initial}. {alternate}",
             "Spacing" if name.replace(" ", "") ==
             alternate.replace(" ", "") else "Spelling"),
            (name, "Initials")
        ]

        for variant, difference in variations:
            records.append({
                "record_id": f"LR{len(records) + 1:03d}",
                "owner_id": f"OWN{owner_id:03d}",
                "owner_name": variant,
                "father_name": father,
                "village": village,
                "difference_type": difference
            })

#Generate 200 labelled name pairs
positive_pairs = []
negative_pairs = []

for first, second in combinations(records, 2):
    same_owner = first["owner_id"] == second["owner_id"]

    if same_owner:
        positive_pairs.append((first, second))
    else:
        negative_pairs.append((first, second))

hard_negatives = [
    (first, second)
    for first, second in negative_pairs
    if first["owner_name"] == second["owner_name"]
]

other_negatives = [
    (first, second)
    for first, second in negative_pairs
    if first["owner_name"] != second["owner_name"]
]

hard_count = min(30, len(hard_negatives))

selected_pairs = (
    random.sample(positive_pairs, 100)
    + random.sample(hard_negatives, hard_count)
    + random.sample(other_negatives, 100 - hard_count)
)

random.shuffle(selected_pairs)

name_pairs = []

for first, second in selected_pairs:
    name_pairs.append({
        "record_id_1": first["record_id"],
        "name_1": first["owner_name"],
        "father_1": first["father_name"],
        "village_1": first["village"],
        "record_id_2": second["record_id"],
        "name_2": second["owner_name"],
        "father_2": second["father_name"],
        "village_2": second["village"],
        "actual_match": int(
            first["owner_id"] == second["owner_id"]
        )
    })

#Generate failed searches and save datasets
failed_candidates = []

for first, second in combinations(records, 2):
    if (
        first["owner_id"] == second["owner_id"]
        and first["difference_type"] == "Original"
        and first["owner_name"] != second["owner_name"]
    ):
        failed_candidates.append({
            "search_name": second["owner_name"],
            "stored_name": first["owner_name"],
            "father_name": first["father_name"],
            "village": first["village"],
            "difference_type": second["difference_type"]
        })

failed_searches = random.sample(failed_candidates, 20)


def save_csv(filename, rows):
    with open(
        DATA_DIR / filename,
        "w",
        newline="",
        encoding="utf-8"
    ) as file:
        writer = csv.DictWriter(
            file, fieldnames=rows[0].keys()
        )
        writer.writeheader()
        writer.writerows(rows)


save_csv("land_records.csv", records)
save_csv("name_pairs.csv", name_pairs)
save_csv("failed_searches.csv", failed_searches)

print("Dataset generation completed")
print("Land records:", len(records))
print("Unique owners:", owner_id)
print("Name pairs:", len(name_pairs))
print("Matching pairs:",
      sum(p["actual_match"] for p in name_pairs))
print("Non-matching pairs:",
      sum(p["actual_match"] == 0 for p in name_pairs))
print("Failed searches:", len(failed_searches))

