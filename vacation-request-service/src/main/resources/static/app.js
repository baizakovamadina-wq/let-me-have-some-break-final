"use strict";

const API = {
    request: "http://localhost:8081/api",
    balance: "http://localhost:8082/api",
    calendar: "http://localhost:8083/api",
    notification: "http://localhost:8084/api"
};

const state = {
    employees: [],
    user: null,
    balance: null,
    vacations: [],
    approvals: [],
    notifications: [],
    page: "dashboard",
    month: new Date(new Date().getFullYear(),
                    new Date().getMonth(), 1),
    decision: null,
    refreshing: false
};

const $ = id => document.getElementById(id);

const STATUS = {
    PENDING: "Pending",
    MANAGER_APPROVED: "Manager approved",
    APPROVED: "Approved",
    REJECTED: "Rejected"
};

const COLORS = {
    PENDING: "#ffffff",
    MANAGER_APPROVED: "#fef08a",
    APPROVED: "#86efac",
    REJECTED: "#fca5a5"
};

const ROLES = {
    EMPLOYEE: "Employee",
    DEPARTMENT_HEAD: "Department head",
    CEO: "CEO",
    FOUNDER: "Founder",
    HR: "HR"
};

function esc(value) {
    return String(value ?? "").replace(
        /[&<>"']/g,
        c => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        }[c])
    );
}

async function api(url, options = {}) {

    const response = await fetch(url, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...options.headers
        }
    });

    if (!response.ok) {
        const error = await response.json()
            .catch(() => ({}));

        throw new Error(
            error.message ||
            error.detail ||
            error.error ||
            `Request failed (${response.status})`
        );
    }

    if (response.status === 204) return null;

    const text = await response.text();

    return text ? JSON.parse(text) : null;
}

function post(url, body) {
    return api(url, {
        method: "POST",
        body: JSON.stringify(body ?? {})
    });
}

function isoDate(date = new Date()) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1)
        .padStart(2, "0");
    const day = String(date.getDate())
        .padStart(2, "0");

    return `${year}-${month}-${day}`;
}

function formatDate(value) {

    if (!value) return "Calculating...";

    return new Date(value.slice(0, 10) + "T00:00:00")
        .toLocaleDateString("en-GB", {
            day: "numeric",
            month: "short",
            year: "numeric"
        });
}

function formatTime(value) {

    if (!value) return "";

    return new Date(value)
        .toLocaleString("en-GB", {
            day: "numeric",
            month: "short",
            hour: "2-digit",
            minute: "2-digit"
        });
}

function initials(name) {
    return String(name || "?")
        .split(" ")
        .filter(Boolean)
        .slice(0, 2)
        .map(part => part[0])
        .join("")
        .toUpperCase();
}

function empty(message) {
    return `<div class="empty-state">${esc(message)}</div>`;
}

function badge(status) {

    const safeStatus = STATUS[status]
        ? status
        : "PENDING";

    return `
        <span class="status-badge
                     status-${safeStatus.toLowerCase()}">
            ${esc(STATUS[safeStatus])}
        </span>
    `;
}

function toast(message, error = false) {

    const element = document.createElement("div");

    element.className = error
        ? "toast error"
        : "toast";

    element.textContent = message;

    $("toast-container").appendChild(element);

    setTimeout(() => element.remove(), 4500);
}

/* EMPLOYEES AND DEMO USER */

async function loadEmployees() {

    state.employees = await api(
        `${API.request}/employees`
    );

    const selected = state.user?.id ||
        Number(localStorage.getItem("break-user")) ||
        6;

    $("employee-select").innerHTML =
        state.employees.map(employee => `
            <option value="${employee.id}">
                ${esc(employee.fullName)}
                - ${esc(ROLES[employee.role] || employee.role)}
            </option>
        `).join("");

    state.user = state.employees.find(
        employee => employee.id === selected
    ) || state.employees[0];

    if (!state.user) {
        throw new Error("No employees registered");
    }

    $("employee-select").value = state.user.id;

    updateProfile();
    renderPeople();
}

function updateProfile() {

    const user = state.user;

    $("profile-avatar").textContent =
        initials(user.fullName);

    $("workspace-role").textContent =
        ROLES[user.role] || user.role;

    $("welcome-message").textContent =
        `Welcome back, ${user.fullName.split(" ")[0]}. ` +
        "Your time belongs to you.";

    $("add-employee-button").hidden =
        !["HR", "CEO", "FOUNDER"].includes(user.role);

    document.querySelectorAll(
        '[data-action="request-vacation"]'
    ).forEach(button => {
        button.hidden = user.role === "FOUNDER";
    });
}

async function switchUser(id) {

    const user = state.employees.find(
        employee => employee.id === Number(id)
    );

    if (!user) return;

    closeDrawer();

    state.user = user;
    state.balance = null;
    state.vacations = [];
    state.approvals = [];
    state.notifications = [];

    localStorage.setItem("break-user", user.id);

    updateProfile();
    renderDashboard();
    renderVacations();
    renderApprovals();
    renderNotifications();

    await refresh();

    toast(`Switched to ${user.fullName}`);
}

/* REFRESH ALL MICROSERVICES */

async function refresh() {

    if (!state.user || state.refreshing) return;

    state.refreshing = true;

    const id = state.user.id;

    try {

        const results = await Promise.allSettled([
            api(`${API.balance}/balances/${id}`),
            api(`${API.request}/applications/employee/${id}`),
            api(`${API.request}/applications/approver/${id}`),
            api(`${API.notification}/notifications/employee/${id}`),
            api(`${API.calendar}/calendar/employees`)
        ]);

        if (state.user.id !== id) return;

        if (results[0].status === "fulfilled") {
            state.balance = results[0].value;
        }

        if (results[1].status === "fulfilled") {
            state.vacations = results[1].value;
        }

        if (results[2].status === "fulfilled") {
            state.approvals = results[2].value;
        }

        if (results[3].status === "fulfilled") {
            state.notifications = results[3].value;
        }

        const online = results.every(
            result => result.status === "fulfilled"
        );

        $("system-status").className =
            `system-status ${online ? "online" : "offline"}`;

        $("system-status").innerHTML = `
            <span class="status-dot"></span>
            ${online
                ? "ALL SERVICES OPERATIONAL"
                : "DATA OR SERVICE UNAVAILABLE"}
        `;

        renderDashboard();
        renderVacations();
        renderApprovals();
        renderNotifications();
        updateCounters();

        if (state.page === "calendar") {
            await renderCalendar();
        }

    } finally {
        state.refreshing = false;
    }
}

function updateCounters() {

    const unread = state.notifications.filter(
        notification => !notification.isRead
    ).length;

    $("notification-count").textContent =
        unread || "";

    $("approval-count").textContent =
        state.approvals.length || "";
}

/* NAVIGATION */

function navigate(page) {

    const target = $(`page-${page}`);

    if (!target) return;

    state.page = page;

    document.querySelectorAll(".page")
        .forEach(element => {
            element.classList.remove("active");
        });

    target.classList.add("active");

    document.querySelectorAll(".nav-item")
        .forEach(element => {
            element.classList.toggle(
                "active",
                element.dataset.page === page
            );
        });

    window.scrollTo({ top: 0, behavior: "smooth" });

    if (page === "calendar") {
        renderCalendar();
    }

    refresh();
}

/* DASHBOARD */

function renderDashboard() {

    const balance = state.balance;

    const accrued = balance?.accruedDays ?? 0;
    const available = balance?.availableDays ?? 0;

    $("available-days").textContent =
        balance ? available : "--";

    $("accrued-days").textContent =
        balance ? accrued : "--";

    $("used-days").textContent =
        balance ? balance.usedDays : "--";

    $("reserved-days").textContent =
        balance ? balance.reservedDays : "--";

    $("form-available-days").textContent =
        balance ? available : "--";

    const percent = accrued > 0
        ? Math.max(0, Math.min(
            100,
            Math.round(available / accrued * 100)
        ))
        : 0;

    $("balance-percent").textContent =
        `${percent}%`;

    $("balance-ring").style.setProperty(
        "--progress",
        `${percent}%`
    );

    const upcoming = state.vacations
        .filter(v =>
            v.status !== "REJECTED" &&
            (v.endDate || v.startDate) >= isoDate()
        )
        .sort((a, b) =>
            a.startDate.localeCompare(b.startDate)
        )[0];

    $("upcoming-vacation").innerHTML = upcoming
        ? `
            <div class="upcoming-header">
                <span class="card-meta">
                    REQUEST #${upcoming.id}
                </span>
                ${badge(upcoming.status)}
            </div>

            <div class="upcoming-date">
                ${formatDate(upcoming.startDate)}
                -
                ${formatDate(upcoming.endDate)}
            </div>

            <p class="upcoming-meta">
                ${upcoming.days} vacation days
                / ${esc(upcoming.reason || "Time off")}
            </p>

            ${approvalFlow(upcoming)}
        `
        : `
            <div class="empty-state">
                <h3>No upcoming breaks.</h3>
                <p>Make some time for yourself.</p>
            </div>
        `;

    $("recent-activity").innerHTML =
        state.notifications.length
        ? state.notifications.slice(0, 4)
            .map(notification => `
                <div class="activity-row">
                    <span class="activity-dot"></span>
                    <div>
                        ${esc(notification.title)}
                    </div>
                    <small>
                        ${formatTime(notification.createdAt)}
                    </small>
                </div>
            `).join("")
        : empty("Your activity will appear here.");
}

function approvalFlow(vacation) {

    const employee = state.employees.find(
        e => e.id === vacation.employeeId
    );

    const multiLevel = employee?.role === "EMPLOYEE";

    const finalApprover = state.employees.find(
        e => e.id === vacation.finalApproverId
    );

    const finalRole = finalApprover
        ? ROLES[finalApprover.role]
        : "Final approval";

    const steps = [
        {
            label: "Requested",
            done: true
        },
        {
            label: "Balance check",
            done: vacation.balanceChecked &&
                  vacation.balanceReserved ||
                  vacation.status === "APPROVED",
            current: !vacation.balanceChecked
        }
    ];

    if (multiLevel) {

        steps.push({
            label: "Manager",
            done: [
                "MANAGER_APPROVED",
                "APPROVED"
            ].includes(vacation.status),
            current: vacation.status === "PENDING" &&
                     vacation.balanceReserved
        });
    }

    steps.push({
        label: finalRole,
        done: vacation.status === "APPROVED",
        current:
            vacation.status === "MANAGER_APPROVED" ||
            (!multiLevel &&
             vacation.status === "PENDING" &&
             vacation.balanceReserved)
    });

    steps.push({
        label: "Completed",
        done: vacation.status === "APPROVED" &&
              vacation.balanceFinalized,
        current: vacation.status === "APPROVED" &&
                 !vacation.balanceFinalized
    });

    if (vacation.status === "REJECTED") {

        return `
            <p style="color:var(--red);margin-top:20px">
                ${esc(vacation.rejectionReason ||
                      "Request rejected")}
            </p>
        `;
    }

    return `
        <div class="approval-flow">

            ${steps.map((step, index) => `
                <div class="flow-step
                    ${step.done ? "done" :
                      step.current ? "current" : ""}">

                    <span class="flow-dot">
                        ${step.done ? "&#10003;" : index + 1}
                    </span>

                    <span>${esc(step.label)}</span>

                </div>
            `).join("")}

        </div>
    `;
}

/* VACATION REQUESTS */

function renderVacations() {

    $("vacation-list").innerHTML =
        state.vacations.length
        ? [...state.vacations]
            .sort((a, b) => b.id - a.id)
            .map(vacation => `
                <article class="request-card">

                    <div class="card-header">
                        <div>
                            <div class="card-meta">
                                REQUEST #${vacation.id}
                            </div>

                            <h3>
                                ${formatDate(vacation.startDate)}
                                -
                                ${formatDate(vacation.endDate)}
                            </h3>
                        </div>

                        ${badge(vacation.status)}
                    </div>

                    <div class="card-details">
                        <div>
                            <small>Vacation days</small>
                            <strong>${vacation.days}</strong>
                        </div>

                        <div>
                            <small>Reason</small>
                            <strong>
                                ${esc(vacation.reason || "-")}
                            </strong>
                        </div>

                        <div>
                            <small>Balance</small>
                            <strong>
                                ${vacation.balanceFinalized
                                    ? "Finalized"
                                    : vacation.balanceReserved
                                    ? "Reserved"
                                    : vacation.balanceChecked
                                    ? "Checked"
                                    : "Checking"}
                            </strong>
                        </div>
                    </div>

                    ${approvalFlow(vacation)}

                    <div class="card-actions">
                        <button class="secondary-button"
                                data-history="${vacation.id}">
                            Approval history
                        </button>
                    </div>

                    <div id="history-${vacation.id}"
                         hidden></div>

                </article>
            `).join("")
        : empty("You have not requested any vacations yet.");
}

async function showHistory(id) {

    const container = $(`history-${id}`);

    if (!container.hidden) {
        container.hidden = true;
        return;
    }

    try {

        const history = await api(
            `${API.request}/applications/${id}/history`
        );

        container.className = "history-list";

        container.innerHTML = history.length
            ? history.map(item => `
                <div class="history-item">
                    <strong>
                        ${esc(item.approverName)}
                        / ${esc(item.action)}
                    </strong>
                    <p>
                        ${esc(item.previousStatus)}
                        &rarr;
                        ${esc(item.newStatus)}
                    </p>
                    <p>${esc(item.comment || "")}</p>
                    <small>
                        ${formatTime(item.createdAt)}
                    </small>
                </div>
            `).join("")
            : empty("No approval decisions yet.");

        container.hidden = false;

    } catch (error) {
        toast(error.message, true);
    }
}

/* VACATION FORM */

function openDrawer(id) {

    closeDrawer();

    $(id).hidden = false;
    $("drawer-overlay").hidden = false;

    document.body.style.overflow = "hidden";
}

function closeDrawer() {

    $("vacation-drawer").hidden = true;
    $("employee-drawer").hidden = true;
    $("drawer-overlay").hidden = true;

    document.body.style.overflow = "";
}

function openVacationForm() {

    if (state.user.role === "FOUNDER") return;

    $("vacation-form").reset();

    $("vacation-start").min = isoDate();
    $("vacation-start").value = isoDate();
    $("vacation-days").value = 5;

    openDrawer("vacation-drawer");

    calculateVacation();
}

let calculationSequence = 0;

async function calculateVacation() {

    const sequence = ++calculationSequence;

    const startDate = $("vacation-start").value;
    const days = Number($("vacation-days").value);

    if (!startDate || days < 1 || days > 365) {

        $("vacation-preview").textContent =
            "Enter a valid date and number of days.";

        return;
    }

    try {

        const result = await api(
            `${API.balance}/balances/calculate` +
            `?startDate=${startDate}&days=${days}`
        );

        if (sequence !== calculationSequence) return;

        const holidays =
            result.calendarDays - result.vacationDays;

        $("vacation-preview").innerHTML = `
            <strong>
                ${formatDate(result.startDate)}
                -
                ${formatDate(result.endDate)}
            </strong>

            <p>${result.vacationDays} vacation days</p>

            <p>${result.calendarDays} calendar days</p>

            <p>${holidays} public holidays excluded</p>

            ${state.balance &&
              days > state.balance.availableDays
                ? `<p style="color:var(--red)">
                    Requested days exceed available balance.
                   </p>`
                : ""}
        `;

    } catch (error) {

        $("vacation-preview").textContent =
            error.message;
    }
}

async function submitVacation(event) {

    event.preventDefault();

    const button = event.target.querySelector(
        'button[type="submit"]'
    );

    button.disabled = true;

    try {

        const result = await post(
            `${API.request}/applications`,
            {
                employeeId: state.user.id,
                startDate: $("vacation-start").value,
                days: Number($("vacation-days").value),
                reason: $("vacation-reason").value
            }
        );

        closeDrawer();

        toast(
            `Request #${result.id} submitted. ` +
            "Checking vacation balance..."
        );

        navigate("vacations");

        setTimeout(refresh, 1200);

    } catch (error) {

        toast(error.message, true);

    } finally {

        button.disabled = false;
    }
}

/* APPROVALS */

function renderApprovals() {

    $("approval-list").innerHTML =
        state.approvals.length
        ? state.approvals.map(vacation => `
            <article class="approval-card">

                <div class="card-header">
                    <div>
                        <div class="card-meta">
                            REQUEST #${vacation.id}
                            / ${esc(vacation.department)}
                        </div>

                        <h3>
                            ${esc(vacation.employeeName)}
                        </h3>
                    </div>

                    ${badge(vacation.status)}
                </div>

                <div class="card-details">

                    <div>
                        <small>Start date</small>
                        <strong>
                            ${formatDate(vacation.startDate)}
                        </strong>
                    </div>

                    <div>
                        <small>End date</small>
                        <strong>
                            ${formatDate(vacation.endDate)}
                        </strong>
                    </div>

                    <div>
                        <small>Vacation days</small>
                        <strong>${vacation.days}</strong>
                    </div>

                    <div>
                        <small>Reason</small>
                        <strong>
                            ${esc(vacation.reason || "-")}
                        </strong>
                    </div>

                </div>

                ${approvalFlow(vacation)}

                <div class="card-actions">

                    <button class="primary-button"
                            data-decision="approve"
                            data-id="${vacation.id}">
                        Approve request
                    </button>

                    <button class="danger-button"
                            data-decision="reject"
                            data-id="${vacation.id}">
                        Reject request
                    </button>

                </div>

            </article>
        `).join("")
        : empty("You're all caught up. No pending approvals.");
}

function openDecision(id, approved) {

    const vacation = state.approvals.find(
        item => item.id === Number(id)
    );

    if (!vacation) return;

    state.decision = {
        id: vacation.id,
        approverId: state.user.id,
        approved
    };

    $("decision-title").textContent = approved
        ? "Approve request."
        : "Reject request.";

    $("decision-details").innerHTML = `
        <strong>${esc(vacation.employeeName)}</strong>
        <p>
            ${formatDate(vacation.startDate)}
            -
            ${formatDate(vacation.endDate)}
        </p>
        <p>${vacation.days} vacation days</p>
    `;

    $("decision-comment").value = "";
    $("decision-comment").required = !approved;

    $("confirm-decision").textContent = approved
        ? "Confirm approval"
        : "Confirm rejection";

    $("confirm-decision").className = approved
        ? "primary-button"
        : "danger-button";

    $("decision-dialog").showModal();
}

async function submitDecision(event) {

    event.preventDefault();

    if (!state.decision) return;

    const button = $("confirm-decision");

    button.disabled = true;

    try {

        await post(
            `${API.request}/applications/` +
            `${state.decision.id}/decision`,
            {
                approverId: state.decision.approverId,
                approved: state.decision.approved,
                comment: $("decision-comment").value
            }
        );

        toast(state.decision.approved
            ? "Vacation request approved."
            : "Vacation request rejected.");

        $("decision-dialog").close();

        state.decision = null;

        await refresh();

        setTimeout(refresh, 1200);

    } catch (error) {

        toast(error.message, true);

    } finally {

        button.disabled = false;
    }
}

/* COMPANY CALENDAR */

let calendarSequence = 0;

async function renderCalendar() {

    const sequence = ++calendarSequence;

    const year = state.month.getFullYear();
    const month = state.month.getMonth() + 1;

    $("calendar-month").textContent =
        state.month.toLocaleDateString("en-GB", {
            month: "long",
            year: "numeric"
        });

    try {

        const data = await api(
            `${API.calendar}/calendar/month` +
            `?year=${year}&month=${month}`
        );

        if (sequence !== calendarSequence) return;

        const selected = $("department-filter").value;

        const departments = [
            ...new Set(
                data.employees.map(e => e.department)
            )
        ].sort();

        $("department-filter").innerHTML =
            '<option value="">All departments</option>' +
            departments.map(department => `
                <option value="${esc(department)}">
                    ${esc(department)}
                </option>
            `).join("");

        $("department-filter").value = selected;

        const employees = data.employees
            .filter(e =>
                !selected || e.department === selected
            )
            .sort((a, b) =>
                a.department.localeCompare(b.department) ||
                a.fullName.localeCompare(b.fullName)
            );

        const days = Array.from(
            { length: data.daysInMonth },
            (_, index) => index + 1
        );

        const holidays = new Set([
            "01-01", "01-02", "03-08",
            "03-21", "03-22", "03-23",
            "05-01", "05-07", "05-09",
            "07-06", "08-30", "10-25", "12-16"
        ]);

        function dayClass(day) {

            const date = new Date(year, month - 1, day);
            const iso = isoDate(date);

            return [
                [0, 6].includes(date.getDay())
                    ? "weekend" : "",
                holidays.has(iso.slice(5))
                    ? "holiday" : "",
                iso === isoDate()
                    ? "today" : ""
            ].join(" ");
        }

        $("calendar-container").innerHTML = `
            <table class="calendar-table"
                   style="min-width:${205 + days.length * 31}px">

                <thead>
                    <tr>
                        <th class="employee-column">
                            EMPLOYEE
                        </th>

                        ${days.map(day => `
                            <th class="${dayClass(day)}">
                                ${day}
                                <br>
                                ${new Date(
                                    year, month - 1, day
                                ).toLocaleDateString(
                                    "en-GB",
                                    { weekday: "short" }
                                ).slice(0, 2)}
                            </th>
                        `).join("")}

                    </tr>
                </thead>

                <tbody>

                    ${employees.map(employee => `
                        <tr>

                            <td class="employee-column">
                                <strong>
                                    ${esc(employee.fullName)}
                                </strong>
                                <small>
                                    ${esc(employee.department)}
                                </small>
                            </td>

                            ${days.map(day => {

                                const date = isoDate(
                                    new Date(year, month - 1, day)
                                );

                                const entries = data.entries
                                    .filter(entry =>
                                        entry.employeeId ===
                                            employee.employeeId &&
                                        entry.startDate <= date &&
                                        (entry.endDate ||
                                         entry.startDate) >= date
                                    );

                                const entry = entries.find(
                                    e => e.status === "APPROVED"
                                ) || entries.find(
                                    e => e.status ===
                                         "MANAGER_APPROVED"
                                ) || entries.find(
                                    e => e.status === "PENDING"
                                ) || entries[0];

                                if (!entry) {
                                    return `
                                        <td class="calendar-cell
                                            ${dayClass(day)}">
                                        </td>
                                    `;
                                }

                                const description = entries
                                    .map(e =>
                                        `#${e.requestId}: ` +
                                        `${STATUS[e.status]} | ` +
                                        `${e.startDate} - ${e.endDate}`
                                    ).join("; ");

                                return `
                                    <td class="calendar-cell
                                        has-vacation ${dayClass(day)}"
                                        style="--vacation-color:
                                            ${COLORS[entry.status] ||
                                              "#ffffff"}"
                                        title="${esc(description)}">
                                    </td>
                                `;

                            }).join("")}

                        </tr>
                    `).join("")}

                </tbody>

            </table>
        `;

    } catch (error) {

        $("calendar-container").innerHTML =
            empty("Calendar service is unavailable.");
    }
}

function changeMonth(amount) {

    state.month = new Date(
        state.month.getFullYear(),
        state.month.getMonth() + amount,
        1
    );

    renderCalendar();
}

/* NOTIFICATIONS */

function renderNotifications() {

    $("notification-list").innerHTML =
        state.notifications.length
        ? state.notifications.map(notification => `
            <article class="notification-card
                ${notification.isRead ? "" : "unread"}">

                <div class="notification-icon">
                    ${notification.type === "VACATION_REJECTED"
                        ? "!"
                        : notification.type === "PREPARE_DOCUMENTS"
                        ? "&#9636;"
                        : "&#10003;"}
                </div>

                <div class="notification-body">

                    <h3>${esc(notification.title)}</h3>

                    <p>${esc(notification.message)}</p>

                    <small>
                        ${formatTime(notification.createdAt)}
                        / REQUEST #${notification.requestId}
                    </small>

                </div>

                ${notification.isRead
                    ? ""
                    : `<button class="text-button"
                               data-read="${notification.id}">
                           Mark as read
                       </button>`}

            </article>
        `).join("")
        : empty("Your inbox is empty.");
}

async function markRead(id) {

    try {

        await post(
            `${API.notification}/notifications/${id}/read`
        );

        await refresh();

    } catch (error) {
        toast(error.message, true);
    }
}

async function markAllRead() {

    try {

        await post(
            `${API.notification}/notifications/employee/` +
            `${state.user.id}/read-all`
        );

        await refresh();

        toast("All notifications marked as read.");

    } catch (error) {
        toast(error.message, true);
    }
}

/* EMPLOYEE DIRECTORY */

function renderPeople() {

    $("employee-list").innerHTML =
        state.employees.map(employee => `
            <article class="person-card">

                <div class="avatar">
                    ${esc(initials(employee.fullName))}
                </div>

                <h3>${esc(employee.fullName)}</h3>

                <p>${esc(employee.position)}</p>

                <p>${esc(employee.department)}</p>

                <p>
                    Joined ${formatDate(employee.hireDate)}
                </p>

                <span class="role-label">
                    ${esc(ROLES[employee.role] ||
                          employee.role)}
                </span>

            </article>
        `).join("");
}

function openEmployeeForm() {

    if (!["HR", "CEO", "FOUNDER"]
        .includes(state.user.role)) return;

    $("employee-form").reset();

    $("employee-form")
        .querySelector('[name="hireDate"]')
        .max = isoDate();

    $("employee-form")
        .querySelector('[name="hireDate"]')
        .value = isoDate();

    $("new-employee-manager").innerHTML =
        '<option value="">No manager</option>' +
        state.employees
            .filter(employee =>
                ["DEPARTMENT_HEAD", "CEO", "FOUNDER"]
                    .includes(employee.role)
            )
            .map(employee => `
                <option value="${employee.id}">
                    ${esc(employee.fullName)}
                    - ${esc(employee.department)}
                </option>
            `).join("");

    openDrawer("employee-drawer");
}

async function submitEmployee(event) {

    event.preventDefault();

    const button = event.target.querySelector(
        'button[type="submit"]'
    );

    button.disabled = true;

    const data = Object.fromEntries(
        new FormData(event.target)
    );

    data.managerId = data.managerId
        ? Number(data.managerId)
        : null;

    try {

        await post(
            `${API.request}/employees`,
            data
        );

        closeDrawer();

        await loadEmployees();
        await refresh();

        toast("Employee registered successfully.");

    } catch (error) {

        toast(error.message, true);

    } finally {

        button.disabled = false;
    }
}

/* EVENT HANDLERS */

document.addEventListener("click", event => {

    const element = event.target.closest(
        "[data-page], [data-action], " +
        "[data-decision], [data-read], [data-history]"
    );

    if (!element) return;

    if (element.dataset.page) {

        event.preventDefault();
        navigate(element.dataset.page);
    }

    if (element.dataset.action === "request-vacation") {
        openVacationForm();
    }

    if (element.dataset.action === "add-employee") {
        openEmployeeForm();
    }

    if (element.dataset.action === "close-drawer") {
        closeDrawer();
    }

    if (element.dataset.decision) {

        openDecision(
            element.dataset.id,
            element.dataset.decision === "approve"
        );
    }

    if (element.dataset.read) {
        markRead(element.dataset.read);
    }

    if (element.dataset.history) {
        showHistory(element.dataset.history);
    }
});

$("employee-select").addEventListener(
    "change",
    event => switchUser(event.target.value)
);

$("vacation-start").addEventListener(
    "change",
    calculateVacation
);

$("vacation-days").addEventListener(
    "input",
    calculateVacation
);

$("vacation-form").addEventListener(
    "submit",
    submitVacation
);

$("employee-form").addEventListener(
    "submit",
    submitEmployee
);

$("decision-form").addEventListener(
    "submit",
    submitDecision
);

$("cancel-decision").addEventListener(
    "click",
    () => $("decision-dialog").close()
);

$("drawer-overlay").addEventListener(
    "click",
    closeDrawer
);

$("previous-month").addEventListener(
    "click",
    () => changeMonth(-1)
);

$("next-month").addEventListener(
    "click",
    () => changeMonth(1)
);

$("department-filter").addEventListener(
    "change",
    renderCalendar
);

$("mark-all-read").addEventListener(
    "click",
    markAllRead
);

document.addEventListener("keydown", event => {

    if (event.key === "Escape") {
        closeDrawer();
    }
});

/* APPLICATION STARTUP */

async function init() {

    try {

        await loadEmployees();
        await refresh();

        setInterval(refresh, 3000);

    } catch (error) {

        $("system-status").className =
            "system-status offline";

        $("system-status").innerHTML = `
            <span class="status-dot"></span>
            CONNECTION FAILED
        `;

        toast(
            "Unable to initialize workspace: " +
            error.message,
            true
        );
    }
}

init();
