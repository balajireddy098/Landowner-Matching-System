import csv
from pathlib import Path
from matcher import match_records, MATCH_THRESHOLD

ROOT = Path(__file__).resolve().parent.parent

with open(ROOT / "data" / "name_pairs.csv",
          encoding="utf-8") as file:
    pairs = list(csv.DictReader(file))

tp = tn = fp = fn = 0
results = []

for pair in pairs:

    result = match_records(
        pair["name_1"],
        pair["father_1"],
        pair["village_1"],
        pair["name_2"],
        pair["father_2"],
        pair["village_2"]
    )

    actual = int(pair["actual_match"])
    predicted = int(result["probable_match"])

    if actual == 1 and predicted == 1:
        tp += 1
        outcome = "TP"

    elif actual == 0 and predicted == 0:
        tn += 1
        outcome = "TN"

    elif actual == 0 and predicted == 1:
        fp += 1
        outcome = "FP"

    else:
        fn += 1
        outcome = "FN"

    results.append({
        **pair,
        **result,
        "predicted_match": predicted,
        "outcome": outcome
    })

accuracy = (tp + tn) / len(pairs)

precision = tp / (tp + fp) if tp + fp else 0

recall = tp / (tp + fn) if tp + fn else 0

f1 = (
    2 * precision * recall / (precision + recall)
    if precision + recall else 0
)

print("MATCHING ENGINE EVALUATION")
print("Total pairs:", len(pairs))
print("Threshold:", MATCH_THRESHOLD)

print("\nConfusion Matrix")
print("True Positives:", tp)
print("True Negatives:", tn)
print("False Positives:", fp)
print("False Negatives:", fn)

print("\nEvaluation Metrics")
print(f"Accuracy: {accuracy:.2%}")
print(f"Precision: {precision:.2%}")
print(f"Recall: {recall:.2%}")
print(f"F1 Score: {f1:.2%}")

print("\nRecall Target:",
      "PASS" if recall >= 0.90 else "FAIL")

with open(ROOT / "outputs" / "evaluation_results.csv",
          "w", newline="", encoding="utf-8") as file:

    writer = csv.DictWriter(
        file, fieldnames=results[0].keys()
    )

    writer.writeheader()
    writer.writerows(results)

print("Evaluation results saved successfully") 