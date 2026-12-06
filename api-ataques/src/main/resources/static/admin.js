const adminMessages = {
    pt: {
        heading: "Gerenciar registros", newRecord: "Novo ataque", help: "Apenas o perfil administrador pode criar, editar e excluir logicamente.",
        save: "Salvar registro", update: "Salvar alterações", cancel: "Cancelar", manage: "Gerenciar",
        edit: "Editar", remove: "Excluir", confirmDelete: "Excluir logicamente o ataque ", saved: "Registro salvo.",
        deleted: "Registro excluído logicamente.", requestError: "Não foi possível concluir a operação.",
        fields: {
            timestamp: "Data e hora", sourceIpAddress: "IP de origem", destinationIpAddress: "IP de destino",
            sourcePort: "Porta de origem", destinationPort: "Porta de destino", protocol: "Protocolo",
            packetLength: "Tamanho do pacote", packetType: "Tipo do pacote", trafficType: "Tipo de tráfego",
            payloadData: "Dados do conteúdo", malwareIndicators: "Indicadores de malware",
            anomalyScores: "Pontuação de anomalia", alertsWarnings: "Alertas e avisos",
            attackType: "Tipo de ataque", attackSignature: "Assinatura do ataque", actionTaken: "Ação tomada",
            severityLevel: "Nível de gravidade", userInformation: "Informações do usuário",
            deviceInformation: "Informações do dispositivo", networkSegment: "Segmento de rede",
            geoLocationData: "Geolocalização", proxyInformation: "Informações do proxy",
            firewallLogs: "Logs do firewall", idsIpsAlerts: "Alertas IDS/IPS", logSource: "Origem do log"
        }
    },
    en: {
        heading: "Manage records", newRecord: "New attack", help: "Only administrators can create, edit and soft-delete records.",
        save: "Save record", update: "Save changes", cancel: "Cancel", manage: "Manage",
        edit: "Edit", remove: "Delete", confirmDelete: "Soft-delete attack ", saved: "Record saved.",
        deleted: "Record soft-deleted.", requestError: "Could not complete the operation.",
        fields: {
            timestamp: "Timestamp", sourceIpAddress: "Source IP", destinationIpAddress: "Destination IP",
            sourcePort: "Source port", destinationPort: "Destination port", protocol: "Protocol",
            packetLength: "Packet length", packetType: "Packet type", trafficType: "Traffic type",
            payloadData: "Payload data", malwareIndicators: "Malware indicators",
            anomalyScores: "Anomaly score", alertsWarnings: "Alerts and warnings",
            attackType: "Attack type", attackSignature: "Attack signature", actionTaken: "Action taken",
            severityLevel: "Severity level", userInformation: "User information",
            deviceInformation: "Device information", networkSegment: "Network segment",
            geoLocationData: "Geolocation", proxyInformation: "Proxy information",
            firewallLogs: "Firewall logs", idsIpsAlerts: "IDS/IPS alerts", logSource: "Log source"
        }
    }
};

const adminPanel = document.querySelector("#admin-panel");
const adminForm = document.querySelector("#attack-form");
const adminFields = document.querySelector("#attack-fields");
const adminTableHeading = document.querySelector("#manage-heading");
const adminStatus = document.querySelector("#status");
const adminFilterForm = document.querySelector("#filter-form");
const adminRecords = document.querySelector("#records");
const adminUsername = document.querySelector("#username");
const adminPassword = document.querySelector("#password");
const adminLanguage = document.querySelector("#language");
let editingId = null;

const fields = [
    ["timestamp", "datetime-local"], ["sourceIpAddress", "text"], ["destinationIpAddress", "text"],
    ["sourcePort", "number"], ["destinationPort", "number"], ["protocol", "text"],
    ["packetLength", "number"], ["packetType", "text"], ["trafficType", "text"],
    ["payloadData", "textarea"], ["malwareIndicators", "text"], ["anomalyScores", "number"],
    ["alertsWarnings", "text"], ["attackType", "text"], ["attackSignature", "text"],
    ["actionTaken", "text"], ["severityLevel", "text"], ["userInformation", "textarea"],
    ["deviceInformation", "textarea"], ["networkSegment", "text"], ["geoLocationData", "textarea"],
    ["proxyInformation", "text"], ["firewallLogs", "textarea"], ["idsIpsAlerts", "text"], ["logSource", "text"]
];

function adminText(key) {
    return adminMessages[adminLanguage.value][key];
}

function adminHeaders() {
    const user = adminUsername.value.trim();
    const pass = adminPassword.value;
    if (!user || !pass) throw new Error(adminLanguage.value === "pt" ? "Informe usuário e senha." : "Enter a username and password.");
    return {
        Authorization: "Basic " + btoa(user + ":" + pass),
        "Accept-Language": adminLanguage.value === "pt" ? "pt-BR" : "en",
        Accept: "application/json"
    };
}

function setAdminStatus(message) {
    adminStatus.textContent = message;
    adminStatus.classList.toggle("visible", Boolean(message));
}

function updateAdminLabels() {
    const messages = adminMessages[adminLanguage.value];
    document.querySelector("#admin-title").textContent = messages.heading;
    document.querySelector("#admin-help").textContent = messages.help;
    document.querySelector("#new-record").textContent = messages.newRecord;
    document.querySelector("#cancel-edit").textContent = messages.cancel;
    adminTableHeading.textContent = messages.manage;
    document.querySelectorAll(".admin-field-label").forEach(label => {
        label.textContent = messages.fields[label.dataset.field];
    });
    document.querySelectorAll(".edit-record").forEach(button => button.textContent = messages.edit);
    document.querySelectorAll(".delete-record").forEach(button => button.textContent = messages.remove);
    document.querySelector("#save-record").textContent = editingId === null ? messages.save : messages.update;
}

function buildAdminForm() {
    fields.forEach(([name, type]) => {
        const label = document.createElement("label");
        const caption = document.createElement("span");
        caption.className = "admin-field-label";
        caption.dataset.field = name;
        const field = type === "textarea" ? document.createElement("textarea") : document.createElement("input");
        field.id = "field-" + name;
        field.name = name;
        if (type !== "textarea") {
            field.type = type;
            if (type === "number") field.step = "any";
        }
        label.append(caption, field);
        adminFields.append(label);
    });
    updateAdminLabels();
}

function decorateRows() {
    if (adminPanel.hidden) return;
    adminTableHeading.hidden = false;
    adminRecords.querySelectorAll("tr").forEach(row => {
        const cells = row.querySelectorAll("td");
        if (cells.length !== 7) return;
        const id = cells[0].textContent;
        const cell = document.createElement("td");
        cell.className = "manage-cell";

        const editButton = document.createElement("button");
        editButton.className = "button button-secondary edit-record";
        editButton.type = "button";
        editButton.textContent = adminText("edit");
        editButton.addEventListener("click", () => loadForEdit(id));

        const deleteButton = document.createElement("button");
        deleteButton.className = "button button-secondary delete-record";
        deleteButton.type = "button";
        deleteButton.textContent = adminText("remove");
        deleteButton.addEventListener("click", () => softDelete(id));

        cell.append(editButton, deleteButton);
        row.append(cell);
    });
}

async function checkAdminAccess() {
    try {
        const response = await fetch("/api/ataques/admin/acesso", { headers: adminHeaders() });
        const allowed = response.ok;
        adminPanel.hidden = !allowed;
        adminTableHeading.hidden = !allowed;
        if (allowed) decorateRows();
    } catch {
        adminPanel.hidden = true;
        adminTableHeading.hidden = true;
    }
}

async function loadForEdit(id) {
    setAdminStatus("");
    try {
        const response = await fetch("/api/ataques/" + encodeURIComponent(id), { headers: adminHeaders() });
        const attack = await response.json();
        if (!response.ok) throw new Error(attack.message || adminText("requestError"));
        editingId = id;
        fields.forEach(([name, type]) => {
            let value = attack[name] ?? "";
            if (type === "datetime-local" && value) value = value.slice(0, 16);
            document.querySelector("#field-" + name).value = value;
        });
        document.querySelector("#save-record").textContent = adminText("update");
        adminForm.hidden = false;
        adminForm.scrollIntoView({ behavior: "smooth", block: "start" });
    } catch (error) {
        setAdminStatus(error.message || adminText("requestError"));
    }
}

function formPayload() {
    const data = {};
    fields.forEach(([name, type]) => {
        const value = document.querySelector("#field-" + name).value;
        if (type === "number") {
            data[name] = value === "" ? null : Number(value);
        } else {
            data[name] = value === "" ? null : value;
        }
    });
    return data;
}

adminForm.addEventListener("submit", async event => {
    event.preventDefault();
    setAdminStatus("");
    try {
        const creating = editingId === null;
        const url = creating ? "/api/ataques" : "/api/ataques/" + encodeURIComponent(editingId);
        const response = await fetch(url, {
            method: creating ? "POST" : "PUT",
            headers: { ...adminHeaders(), "Content-Type": "application/json" },
            body: JSON.stringify(formPayload())
        });
        const body = await response.json().catch(() => ({}));
        if (!response.ok) throw new Error(body.message || adminText("requestError"));
        resetAdminForm();
        adminFilterForm.requestSubmit();
        setAdminStatus(adminText("saved"));
    } catch (error) {
        setAdminStatus(error.message || adminText("requestError"));
    }
});

async function softDelete(id) {
    if (!window.confirm(adminText("confirmDelete") + id + "?")) return;
    setAdminStatus("");
    try {
        const response = await fetch("/api/ataques/" + encodeURIComponent(id), {
            method: "DELETE",
            headers: adminHeaders()
        });
        if (!response.ok) {
            const body = await response.json().catch(() => ({}));
            throw new Error(body.message || adminText("requestError"));
        }
        adminFilterForm.requestSubmit();
        setAdminStatus(adminText("deleted"));
    } catch (error) {
        setAdminStatus(error.message || adminText("requestError"));
    }
}

function resetAdminForm() {
    editingId = null;
    adminForm.reset();
    adminForm.hidden = true;
    document.querySelector("#save-record").textContent = adminText("save");
}

document.querySelector("#new-record").addEventListener("click", () => {
    resetAdminForm();
    adminForm.hidden = false;
    adminForm.scrollIntoView({ behavior: "smooth", block: "start" });
});

document.querySelector("#cancel-edit").addEventListener("click", resetAdminForm);
adminFilterForm.addEventListener("submit", checkAdminAccess);
adminLanguage.addEventListener("change", updateAdminLabels);
new MutationObserver(decorateRows).observe(adminRecords, { childList: true, subtree: true });
buildAdminForm();