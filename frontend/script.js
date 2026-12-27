// Access HTML elements
const $ = id => document.getElementById(id);

// Display status messages
function showMessage(message, type = "success") {
    $("message").textContent = message;
    $("message").className = type;
}

// Switch between application sections
function showSection(sectionId) {
    document.querySelectorAll("main section").forEach(section => {
        section.hidden = section.id !== sectionId;
    });

    showMessage("");
}

// Send GET requests
async function getData(url) {
    const response = await fetch(url);

    if (!response.ok) {
        throw new Error("Request failed: " + response.status);
    }

    return response.json();
}

// Send POST requests with CSRF protection
async function postData(url, data) {
    const csrf = await getData("/api/links/csrf");

    const response = await fetch(url, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            [csrf.headerName]: csrf.token
        },
        body: JSON.stringify(data)
    });

    return {
        status: response.status,
        data: await response.json()
    };
}

// Create HTML elements safely
function createElement(tag, text, className = "") {
    const element = document.createElement(tag);

    element.textContent = text;
    element.className = className;

    return element;
}

// Load dashboard and land records
async function loadDashboard() {
    const [health, records, links, audits] = await Promise.all([
        getData("/api/health"),
        getData("/api/records"),
        getData("/api/links"),
        getData("/api/links/audit")
    ]);

    $("totalRecords").textContent = health.total_records;
    $("totalLinks").textContent = links.length;
    $("totalAudits").textContent = audits.length;

    const selectedId = $("recordSelect").value;

    $("recordSelect").replaceChildren();

    records.forEach(record => {
        const option = createElement(
            "option",
            record.record_id + " - " + record.owner_name
        );

        option.value = record.record_id;

        $("recordSelect").appendChild(option);
    });

    if (records.some(record => record.record_id === selectedId)) {
        $("recordSelect").value = selectedId;
    }

    renderTable("linksBody", links, [
        "record_id_1",
        "record_id_2",
        "match_score",
        "approved_by",
        "approved_at"
    ]);

    renderTable("auditBody", audits, [
        "record_id_1",
        "record_id_2",
        "action",
        "officer_name",
        "action_time"
    ]);
}

// Display database results in tables
function renderTable(tableId, records, columns) {
    const table = $(tableId);

    table.replaceChildren();

    records.forEach(record => {
        const row = document.createElement("tr");

        columns.forEach(column => {
            row.appendChild(
                createElement("td", record[column] ?? "-")
            );
        });

        table.appendChild(row);
    });
}

// Display landowner information
function recordCard(record) {
    const card = createElement("div", "", "record-card");

    card.append(
        createElement("h3", record.owner_name),
        createElement("p", "Record ID: " + record.record_id),
        createElement("p", "Father: " + record.father_name),
        createElement("p", "Village: " + record.village)
    );

    return card;
}

// Display matching candidates
function renderMatches(containerId, matches, selectedId = null) {
    const container = $(containerId);

    container.replaceChildren();

    if (matches.length === 0) {
        container.appendChild(
            createElement("p", "No probable matches found.")
        );
        return;
    }

    matches.forEach(candidate => {
        const record = candidate.record;
        const scores = candidate.scores;

        const card = recordCard(record);

        card.append(
            createElement(
                "p",
                "Match Score: " + scores.match_score + "%",
                "score"
            ),
            createElement(
                "p",
                "Spelling: " + scores.name_score + "%"
                + " | Sound: " + scores.sound_score + "%"
            ),
            createElement(
                "p",
                "Father: " + scores.father_score + "%"
                + " | Village: " + scores.village_score + "%"
            )
        );

        // Review buttons only for existing records
        if (selectedId !== null) {
            const actions = createElement("div", "", "actions");

            const approve = createElement(
                "button", "Approve Link", "approve"
            );

            const reject = createElement(
                "button", "Reject Match", "reject"
            );

            approve.onclick = () => reviewMatch(
                "approve", selectedId, record.record_id, actions
            );

            reject.onclick = () => reviewMatch(
                "reject", selectedId, record.record_id, actions
            );

            actions.append(approve, reject);
            card.appendChild(actions);
        }

        container.appendChild(card);
    });
}

// Search probable matches
$("searchForm").addEventListener("submit", async event => {
    event.preventDefault();

    const id = $("recordSelect").value;
    const button = event.target.querySelector("button");

    button.disabled = true;

    $("selectedRecord").replaceChildren();
    $("matchResults").replaceChildren();

    showMessage("Searching for probable matches...", "warning");

    try {
        const record = await getData(
            "/api/records/" + encodeURIComponent(id)
        );

        $("selectedRecord").appendChild(recordCard(record));

        const matches = await getData(
            "/api/matches/search/" + encodeURIComponent(id)
        );

        renderMatches("matchResults", matches, id);

        showMessage(matches.length + " probable matches found.");

    } catch (error) {
        showMessage(error.message, "error");

    } finally {
        button.disabled = false;
    }
});

// Approve or reject a matching candidate
async function reviewMatch(action, id1, id2, actions) {
    const confirmed = confirm(
        "Confirm " + action + " for " + id1 + " and " + id2 + "?"
    );

    if (!confirmed) return;

    const buttons = actions.querySelectorAll("button");

    buttons.forEach(button => button.disabled = true);

    try {
        const result = await postData(
            "/api/links/" + action,
            {
                record_id_1: id1,
                record_id_2: id2
            }
        );

        if (result.status === 200) {
            actions.replaceChildren(
                createElement("strong", result.data.status)
            );

            showMessage("Match successfully " + result.data.status);

            await loadDashboard();

        } else if (result.status === 409) {
            showMessage("These records are already linked.", "warning");

        } else {
            showMessage(
                "Review failed: HTTP " + result.status,
                "error"
            );
        }

    } catch (error) {
        showMessage(error.message, "error");

    } finally {
        buttons.forEach(button => button.disabled = false);
    }
}

// Register a new land record
$("newRecordForm").addEventListener("submit", async event => {
    event.preventDefault();

    const button = event.target.querySelector("button");

    button.disabled = true;

    $("newRecordResults").replaceChildren();

    const record = {
        record_id: $("recordId").value.trim(),
        owner_name: $("ownerName").value.trim(),
        father_name: $("fatherName").value.trim(),
        village: $("village").value.trim()
    };

    showMessage("Validating new land record...", "warning");

    try {
        const result = await postData("/api/records", record);

        if (result.status === 201) {
            showMessage("New land record registered successfully.");

            $("newRecordForm").reset();

            await loadDashboard();

        } else if (result.data.status === "REVIEW_REQUIRED") {
            showMessage(
                "Probable existing owners found. Registration blocked.",
                "warning"
            );

            renderMatches(
                "newRecordResults",
                result.data.candidates
            );

        } else if (result.status === 409) {
            showMessage("Record ID already exists.", "error");

        } else if (result.status === 503) {
            showMessage(
                "Matching service unavailable. Registration blocked.",
                "error"
            );

        } else {
            showMessage(
                "Registration failed: HTTP " + result.status,
                "error"
            );
        }

    } catch (error) {
        showMessage(error.message, "error");

    } finally {
        button.disabled = false;
    }
});

// Initialize the application
loadDashboard().catch(error => {
    showMessage(error.message, "error");
});