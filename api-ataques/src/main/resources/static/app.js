const translations = {
    pt: {
        language: "Idioma", eyebrow: "PAINEL DE CONSULTA", title: "Ataques cibernéticos",
        subtitle: "Pesquise, filtre e explore os registros armazenados.", accessEyebrow: "ACESSO À API",
        credentials: "Credenciais", basicAuth: "Basic Auth", username: "Usuário", password: "Senha",
        filtersEyebrow: "CONSULTA", filters: "Filtros", attackType: "Tipo de ataque",
        protocol: "Protocolo", severity: "Gravidade", sourceIp: "IP de origem",
        search: "Buscar registros", clear: "Limpar", resultsEyebrow: "BANCO DE DADOS",
        results: "Registros", report: "Baixar relatório CSV", id: "ID", timestamp: "Data e hora",
        source: "Origem", destination: "Destino", attack: "Ataque", action: "Ação",
        empty: "Informe as credenciais e faça uma busca.", pageInfo: "Página 0 de 0 · 0 registros",
        previous: "Anterior", next: "Próxima", statsEyebrow: "VISÃO GERAL",
        stats: "Ataques por tipo", statsHint: "As estatísticas aparecem após a primeira busca.",
        footer: "Projeto acadêmico · API REST de ataques cibernéticos",
        loginRequired: "Informe usuário e senha.", noResults: "Nenhum registro encontrado.",
        page: (current, total, count) => "Página " + current + " de " + total + " · " + count + " registros",
        loadError: "Não foi possível carregar os dados.", reportError: "Não foi possível gerar o relatório.",
        reportReady: "Relatório CSV baixado."
    },
    en: {
        language: "Language", eyebrow: "DATA EXPLORER", title: "Cybersecurity attacks",
        subtitle: "Search, filter and explore the stored records.", accessEyebrow: "API ACCESS",
        credentials: "Credentials", basicAuth: "Basic Auth", username: "Username", password: "Password",
        filtersEyebrow: "QUERY", filters: "Filters", attackType: "Attack type",
        protocol: "Protocol", severity: "Severity", sourceIp: "Source IP",
        search: "Search records", clear: "Clear", resultsEyebrow: "DATABASE",
        results: "Records", report: "Download CSV report", id: "ID", timestamp: "Date and time",
        source: "Source", destination: "Destination", attack: "Attack", action: "Action",
        empty: "Enter your credentials and search.", pageInfo: "Page 0 of 0 · 0 records",
        previous: "Previous", next: "Next", statsEyebrow: "OVERVIEW",
        stats: "Attacks by type", statsHint: "Statistics appear after the first search.",
        footer: "Academic project · Cybersecurity attacks REST API",
        loginRequired: "Enter a username and password.", noResults: "No records found.",
        page: (current, total, count) => "Page " + current + " of " + total + " · " + count + " records",
        loadError: "Could not load the data.", reportError: "Could not generate the report.",
        reportReady: "CSV report downloaded."
    }
};

const language = document.querySelector("#language");
const username = document.querySelector("#username");
const password = document.querySelector("#password");
const filterForm = document.querySelector("#filter-form");
const records = document.querySelector("#records");
const pageInfo = document.querySelector("#page-info");
const statusBox = document.querySelector("#status");
const previousButton = document.querySelector("#previous");
const nextButton = document.querySelector("#next");
const statsBox = document.querySelector("#stats");
let currentPage = 0;
let totalPages = 0;
let currentLanguage = "pt";

function text(key, ...args) {
    const value = translations[currentLanguage][key];
    return typeof value === "function" ? value(...args) : value;
}

function applyTranslations() {
    currentLanguage = language.value;
    document.documentElement.lang = currentLanguage === "pt" ? "pt-BR" : "en";
    document.querySelectorAll("[data-i18n]").forEach(element => {
        element.textContent = text(element.dataset.i18n);
    });
}

function setStatus(message) {
    statusBox.textContent = message;
    statusBox.classList.toggle("visible", Boolean(message));
}

function authHeaders() {
    const user = username.value.trim();
    const pass = password.value;
    if (!user || !pass) throw new Error(text("loginRequired"));
    return {
        Authorization: "Basic " + btoa(user + ":" + pass),
        "Accept-Language": currentLanguage === "pt" ? "pt-BR" : "en"
    };
}

async function apiJson(url) {
    const response = await fetch(url, {
        headers: { ...authHeaders(), Accept: "application/json" }
    });
    const body = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(body.message || text("loadError"));
    return body;
}

function renderRows(items) {
    records.replaceChildren();
    if (!items.length) {
        const row = document.createElement("tr");
        const cell = document.createElement("td");
        cell.colSpan = 7;
        cell.className = "empty-cell";
        cell.textContent = text("noResults");
        row.append(cell);
        records.append(row);
        return;
    }
    items.forEach(item => {
        const row = document.createElement("tr");
        [
            item.id, item.timestamp, item.sourceIpAddress, item.destinationIpAddress,
            item.attackType, item.severityLevel, item.actionTaken
        ].forEach(value => {
            const cell = document.createElement("td");
            cell.textContent = value ?? "—";
            row.append(cell);
        });
        records.append(row);
    });
}

async function loadRecords() {
    setStatus("");
    try {
        const query = new URLSearchParams({
            page: String(currentPage), size: "10", sort: "id,asc"
        });
        ["attackType", "protocol", "severityLevel", "sourceIpAddress"].forEach(id => {
            const value = document.querySelector("#" + id).value.trim();
            if (value) query.set(id, value);
        });
        const data = await apiJson("/api/ataques?" + query);
        renderRows(data.content || []);
        totalPages = data.totalPages || 0;
        pageInfo.textContent = text(
            "page", totalPages === 0 ? 0 : currentPage + 1,
            totalPages, data.totalElements || 0
        );
        previousButton.disabled = currentPage <= 0;
        nextButton.disabled = totalPages === 0 || currentPage >= totalPages - 1;
        await loadStats();
    } catch (error) {
        setStatus(error.message || text("loadError"));
    }
}

async function loadStats() {
    try {
        const data = await apiJson("/api/ataques/estatisticas/tipos");
        statsBox.replaceChildren();
        data.forEach(item => {
            const card = document.createElement("div");
            card.className = "stat-card";
            const name = document.createElement("span");
            name.textContent = item.attackType || "—";
            const count = document.createElement("strong");
            count.textContent = item.total;
            card.append(name, count);
            statsBox.append(card);
        });
    } catch (error) {
        statsBox.replaceChildren();
        const message = document.createElement("p");
        message.className = "muted";
        message.textContent = error.message || text("loadError");
        statsBox.append(message);
    }
}

filterForm.addEventListener("submit", event => {
    event.preventDefault();
    currentPage = 0;
    loadRecords();
});

document.querySelector("#clear-filters").addEventListener("click", () => {
    filterForm.reset();
    currentPage = 0;
    loadRecords();
});

previousButton.addEventListener("click", () => {
    if (currentPage > 0) {
        currentPage -= 1;
        loadRecords();
    }
});

nextButton.addEventListener("click", () => {
    if (currentPage + 1 < totalPages) {
        currentPage += 1;
        loadRecords();
    }
});

document.querySelector("#download-report").addEventListener("click", async () => {
    setStatus("");
    try {
        const response = await fetch("/api/ataques/relatorios/por-tipo", { headers: authHeaders() });
        if (!response.ok) {
            const body = await response.json().catch(() => ({}));
            throw new Error(body.message || text("reportError"));
        }
        const file = await response.blob();
        const link = document.createElement("a");
        link.href = URL.createObjectURL(file);
        link.download = "relatorio-ataques-por-tipo.csv";
        link.click();
        URL.revokeObjectURL(link.href);
        setStatus(text("reportReady"));
    } catch (error) {
        setStatus(error.message || text("reportError"));
    }
});

language.addEventListener("change", () => {
    applyTranslations();
    if (password.value) loadRecords();
});

applyTranslations();