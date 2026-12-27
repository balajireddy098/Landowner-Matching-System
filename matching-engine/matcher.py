#Imports and configuration
import re
from rapidfuzz import fuzz

MATCH_THRESHOLD = 85

#Name normalization
def normalize(text):
    text = text.lower()
    text = re.sub(r"[^\w\s]", " ", text)
    return " ".join(text.split())


def normalize_name(name):
    words = normalize(name).split()
    return "".join(sorted(words))


def remove_initials(name):
    words = normalize(name).split()
    return "".join(sorted(
        word for word in words if len(word) > 1
    ))

#Spelling similarity
def spelling_similarity(name1, name2):
    full_score = fuzz.ratio(
        normalize_name(name1),
        normalize_name(name2)
    )

    core_score = fuzz.ratio(
        remove_initials(name1),
        remove_initials(name2)
    )

    compact_score = fuzz.ratio(
        normalize(name1).replace(" ", ""),
        normalize(name2).replace(" ", "")
    )

    return max(full_score, core_score * 0.95, compact_score)

#Phonetic matching
def phonetic_key(name):
    name = remove_initials(name)

    replacements = {
        "sh": "s",
        "ph": "f",
        "th": "t",
        "dh": "d",
        "bh": "b",
        "kh": "k",
        "gh": "g",
        "x": "ks"
    }

    for old, new in replacements.items():
        name = name.replace(old, new)

    name = re.sub(r"[aeiou]", "", name)
    name = re.sub(r"(.)\1+", r"\1", name)

    return name


def phonetic_similarity(name1, name2):
    key1 = phonetic_key(name1)
    key2 = phonetic_key(name2)

    if not key1 or not key2:
        return 0

    return fuzz.ratio(key1, key2)

#Final match score
def match_records(name1, father1, village1,
                  name2, father2, village2):

    name_score = spelling_similarity(name1, name2)

    sound_score = phonetic_similarity(name1, name2)

    father_score = (
        spelling_similarity(father1, father2)
        if father1.strip() and father2.strip()
        else 0
    )

    village_score = (
        100 if normalize(village1)
        and normalize(village1) == normalize(village2)
        else 0
    )

    final_score = (
        name_score * 0.45
        + sound_score * 0.15
        + father_score * 0.25
        + village_score * 0.15
    )

    return {
        "name_score": round(name_score, 2),
        "sound_score": round(sound_score, 2),
        "father_score": round(father_score, 2),
        "village_score": village_score,
        "match_score": round(final_score, 2),
        "probable_match": final_score >= MATCH_THRESHOLD
    }

#Test the matching engine
if __name__ == "__main__":

    test_cases = [
        (
            "Word order",
            "K. Venkata Rao", "Rama Rao", "Village A",
            "Venkata Rao K", "Rama Rao", "Village A"
        ),
        (
            "Missing initial",
            "K. Venkata Rao", "Rama Rao", "Village A",
            "Venkata Rao", "Rama Rao", "Village A"
        ),
        (
            "Spelling difference",
            "K. Venkata Rao", "Rama Rao", "Village A",
            "Venkat Rao", "Rama Rao", "Village A"
        ),
        (
            "Sound similarity",
            "Siva Kumar", "Subba Rao", "Village A",
            "Shiva Kumar", "Subba Rao", "Village A"
        ),
        (
            "Different person",
            "K. Venkata Rao", "Rama Rao", "Village A",
            "K. Venkata Rao", "Krishna Rao", "Village B"
        ),
        (
            "Spacing difference",
            "K. Rama Krishna", "Rama Rao", "Village A",
            "K. Ramakrishna", "Rama Rao", "Village A"
        )
    ]

    for description, *details in test_cases:
        print("\nTest:", description)
        print(match_records(*details))

