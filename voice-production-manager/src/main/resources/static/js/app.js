const API_BASE = "";
const TOKEN_KEY = "vpm_jwt";
const USER_KEY = "vpm_user";

const ROLE_LABELS = {
  ADMIN: "Администратор",
  PROJECT_MANAGER: "Руководитель проекта",
  SOUND_ENGINEER: "Звукорежиссёр"
};
const STATUS_LABELS = {
  CREATED: "Создано", ASSIGNED: "Назначено", IN_PROGRESS: "В работе",
  ON_REVIEW: "На проверке", REVISION_REQUIRED: "Требует доработки",
  ACCEPTED: "Принято", RECORDED: "Записано"
};

const resources = {
  projects: {
    title: "Проекты", singular: "проект", path: "/api/projects", icon: "▣",
    roles: ["ADMIN", "PROJECT_MANAGER"],
    columns: [["name", "Название"], ["description", "Описание"], ["createdAt", "Создан"]],
    fields: [
      {name:"name",label:"Название проекта",required:true},
      {name:"description",label:"Описание",type:"textarea",full:true}
    ]
  },
  actors: {
    title: "Актёры", singular: "актёра", path: "/api/actors", icon: "♙",
    roles: ["ADMIN", "PROJECT_MANAGER"],
    columns: [["fullName","ФИО"],["phone","Телефон"],["email","Email"],["active","Статус"]],
    fields: [
      {name:"fullName",label:"ФИО",required:true},
      {name:"phone",label:"Телефон"},
      {name:"email",label:"Email",type:"email"},
      {name:"notes",label:"Примечания",type:"textarea",full:true},
      {name:"active",label:"Активен",type:"checkbox",default:true}
    ]
  },
  characters: {
    title: "Персонажи", singular: "персонажа", path: "/api/characters", icon: "♟",
    roles: ["ADMIN", "PROJECT_MANAGER"],
    columns: [["name","Имя персонажа"],["projectId","ID проекта"],["description","Описание"]],
    fields: [
      {name:"projectId",label:"ID проекта",type:"number",required:true},
      {name:"name",label:"Имя персонажа",required:true},
      {name:"description",label:"Описание",type:"textarea",full:true}
    ]
  },
  dialogue: {
    title: "Диалоговые реплики", singular: "реплику", path: "/api/dialogue-lines", icon: "☷",
    roles: ["ADMIN", "PROJECT_MANAGER"],
    columns: [["code","Код"],["text","Текст реплики"],["sortOrder","Порядок"],["characterId","ID персонажа"]],
    fields: [
      {name:"characterId",label:"ID персонажа",type:"number",required:true},
      {name:"code",label:"Код реплики"},
      {name:"text",label:"Текст реплики",type:"textarea",required:true,full:true},
      {name:"sortOrder",label:"Порядок",type:"number",required:true,default:1}
    ]
  },
  tasks: {
    title: "Задания", singular: "задание", path: "/api/tasks", icon: "▤",
    roles: ["ADMIN", "PROJECT_MANAGER", "SOUND_ENGINEER"],
    columns: [["title","Название"],["actorId","Актёр"],["status","Статус"],["dueDate","Срок"]],
    fields: [
      {name:"title",label:"Название задания",required:true},
      {name:"actorId",label:"ID актёра",type:"number"},
      {name:"description",label:"Описание",type:"textarea",full:true},
      {name:"dueDate",label:"Срок выполнения",type:"date"},
      {name:"dialogueLineIds",label:"ID реплик (через запятую)",placeholder:"1, 2, 3",full:true}
    ]
  },
  recordings: {
    title: "Записи", singular: "запись", path: "/api/recordings", icon: "◉",
    roles: ["ADMIN", "PROJECT_MANAGER", "SOUND_ENGINEER"],
    columns: [["id","ID"],["taskId","ID задания"],["dialogueLineId","ID реплики"],["takeNumber","Дубль"],["status","Статус"],["durationSeconds","Длительность, сек."]],
    fields: [
      {name:"taskId",label:"ID задания",type:"number",required:true},
      {name:"dialogueLineId",label:"ID реплики",type:"number",required:true},
      {name:"takeNumber",label:"Номер дубля",type:"number",required:true,default:1},
      {name:"durationSeconds",label:"Длительность, секунд",type:"number"},
      {name:"notes",label:"Примечания",type:"textarea",full:true}
    ]
  },
  users: {
    title: "Пользователи", singular: "пользователя", path: "/api/users", icon: "♧",
    roles: ["ADMIN"],
    columns: [["username","Логин"],["role","Роль"],["active","Статус"],["createdAt","Создан"]],
    fields: [
      {name:"username",label:"Логин",required:true},
      {name:"password",label:"Пароль",type:"password",required:true},
      {name:"role",label:"Роль",type:"select",required:true,options:[
        ["PROJECT_MANAGER","Руководитель проекта"],["SOUND_ENGINEER","Звукорежиссёр"],["ADMIN","Администратор"]
      ]}
    ]
  }
};

const navGroups = [
  {label:"ОБЗОР",items:[["dashboard","⌂","Панель управления"]]},
  {label:"ПРОИЗВОДСТВО",items:[["projects","▣","Проекты"],["actors","♙","Актёры"],["characters","♟","Персонажи"],["dialogue","☷","Диалоговые реплики"],["tasks","▤","Задания"],["recordings","◉","Записи"]]},
  {label:"СИСТЕМА",items:[["users","♧","Пользователи"]]}
];

let currentUser = null;
let currentPage = "dashboard";
let currentRows = [];
let editingRecord = null;

const $ = (selector) => document.querySelector(selector);
const token = () => localStorage.getItem(TOKEN_KEY);

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
}
function notify(message, error=false) {
  const toast = document.createElement("div");
  toast.className = "toast" + (error ? " error" : "");
  toast.textContent = message;
  $("#toast-region").appendChild(toast);
  setTimeout(() => toast.remove(), 4200);
}
function roleLabel(role) { return ROLE_LABELS[role] || role || "—"; }

async function api(path, options={}) {
  const headers = {...(options.headers || {})};
  if (token()) headers.Authorization = `Bearer ${token()}`;
  if (options.body && !(options.body instanceof FormData)) headers["Content-Type"] = "application/json";
  let response;
  try {
    response = await fetch(API_BASE + path, {...options, headers});
  } catch {
    throw new Error("Не удалось связаться с сервером. Проверьте, запущено ли приложение.");
  }
  if (response.status === 401) {
    logout(false);
    throw new Error("Сессия завершена. Войдите в систему повторно.");
  }
  if (response.status === 403) throw new Error("Недостаточно прав для выполнения этой операции (403).");
  if (response.status === 204) return null;
  const raw = await response.text();
  let data = null;
  try { data = raw ? JSON.parse(raw) : null; } catch { data = raw; }
  if (!response.ok) {
    const message = (data && (data.message || data.error || data.detail)) || `Ошибка сервера: ${response.status}`;
    throw new Error(message);
  }
  return data;
}

function showLogin() {
  $("#login-screen").classList.remove("hidden");
  $("#app-shell").classList.add("hidden");
}
function showApp() {
  $("#login-screen").classList.add("hidden");
  $("#app-shell").classList.remove("hidden");
  $("#user-name").textContent = currentUser.username;
  $("#user-role").textContent = roleLabel(currentUser.role);
  $("#user-avatar").textContent = currentUser.username.slice(0,1).toUpperCase();
  $("#topbar-user").textContent = currentUser.username;
  renderNav();
  navigate("dashboard");
}
function logout(showMessage=true) {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  currentUser = null;
  showLogin();
  if (showMessage) notify("Вы вышли из системы.");
}
function renderNav() {
  const nav = $("#main-nav");
  nav.innerHTML = "";
  navGroups.forEach(group => {
    const visible = group.items.filter(([key]) => key === "dashboard" || resources[key]?.roles.includes(currentUser.role));
    if (!visible.length) return;
    if (group.label !== "ОБЗОР") {
      const section = document.createElement("div");
      section.className = "nav-section";
      section.textContent = group.label;
      nav.appendChild(section);
    }
    visible.forEach(([key,icon,label]) => {
      const button = document.createElement("button");
      button.className = "nav-item" + (currentPage === key ? " active" : "");
      button.innerHTML = `<span class="nav-icon">${icon}</span><span>${label}</span>`;
      button.addEventListener("click", () => navigate(key));
      nav.appendChild(button);
    });
  });
}
function navigate(page) {
  if (page !== "dashboard" && (!resources[page] || !resources[page].roles.includes(currentUser.role))) {
    notify("У вашей роли нет доступа к этому разделу.", true);
    return;
  }
  currentPage = page;
  renderNav();
  $("#page-breadcrumb").textContent = page === "dashboard" ? "Обзор" : resources[page].title;
  if (page === "dashboard") renderDashboard();
  else renderResource(page);
}

function pageHeading(title, subtitle, action="") {
  return `<div class="page-heading"><div><h1>${title}</h1><p>${subtitle}</p></div>${action}</div>`;
}
function statCard(label,value,note,icon) {
  return `<article class="stat-card"><div class="stat-top"><span>${label}</span><span class="stat-icon">${icon}</span></div><div class="stat-value">${value}</div><div class="stat-note">${note}</div></article>`;
}
function asArray(data) {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.content)) return data.content;
  if (data && Array.isArray(data.data)) return data.data;
  return [];
}
async function safeList(path) {
  try { return asArray(await api(path)); } catch (e) { console.warn(e.message); return []; }
}
async function renderDashboard() {
  const root = $("#page-content");
  root.innerHTML = pageHeading("Панель управления","Ключевые показатели процесса озвучивания и состояние проекта.") +
    `<div class="stats-grid" id="dashboard-stats">${statCard("Актёры","—","Загрузка данных","♙")}${statCard("Персонажи","—","Загрузка данных","♟")}${statCard("Задания","—","Загрузка данных","▤")}${statCard("Записи","—","Загрузка данных","◉")}</div>
    <section class="panel"><div class="panel-head"><div><h2>Последние задания</h2><p>Текущая работа над озвучиванием</p></div><button class="btn btn-ghost btn-small" id="open-tasks">Все задания →</button></div><div class="table-wrap" id="recent-tasks"><div class="empty-state">Загрузка...</div></div></section>
    <p class="access-note">Данные панели формируются на основе доступных вашему аккаунту разделов. Аудиофайлы в системе не хранятся — учитываются только метаданные записей.</p>`;
  const keys = ["actors","characters","tasks","recordings"];
  const lists = await Promise.all(keys.map(k => safeList(resources[k].path)));
  const stats = $("#dashboard-stats");
  if (stats) stats.innerHTML = statCard("Актёры",lists[0].length,"Зарегистрировано в системе","♙") +
    statCard("Персонажи",lists[1].length,"В игровом проекте","♟") +
    statCard("Задания",lists[2].length,"Всего заданий","▤") +
    statCard("Записи",lists[3].length,"Учтено дублей","◉");
  const recent = $("#recent-tasks");
  if (recent) recent.innerHTML = renderTable("tasks",lists[2].slice(-5).reverse(),true);
  $("#open-tasks")?.addEventListener("click",() => navigate("tasks"));
}

async function renderResource(key) {
  const config = resources[key];
  const root = $("#page-content");
  root.innerHTML = pageHeading(config.title, `Управление данными раздела «${config.title.toLowerCase()}».`,
    config.roles.includes(currentUser.role) ? `<button class="btn btn-primary" id="add-record">＋ Добавить ${config.singular}</button>` : "");
  root.insertAdjacentHTML("beforeend",`<div class="toolbar"><div class="search-box"><input id="table-search" placeholder="Поиск по таблице..." aria-label="Поиск"></div><span class="muted" id="row-count">Загрузка данных...</span></div><section class="panel"><div class="table-wrap" id="resource-table"><div class="empty-state">Загрузка...</div></div></section>`);
  try {
    currentRows = asArray(await api(config.path));
    $("#row-count").textContent = `Записей: ${currentRows.length}`;
    $("#resource-table").innerHTML = renderTable(key,currentRows);
    $("#table-search").addEventListener("input",e => {
      const query = e.target.value.toLowerCase();
      const filtered = currentRows.filter(row => JSON.stringify(row).toLowerCase().includes(query));
      $("#resource-table").innerHTML = renderTable(key,filtered);
    });
  } catch (e) {
    $("#row-count").textContent = "Не удалось загрузить данные";
    $("#resource-table").innerHTML = `<div class="empty-state">${escapeHtml(e.message)}</div>`;
  }
  $("#add-record")?.addEventListener("click",() => openEditor(key));
}

function displayValue(key, field, value, row) {
  if (field === "status") {
    const label = STATUS_LABELS[value] || value || "—";
    const cls = String(value || "").toLowerCase();
    return `<span class="status status-${escapeHtml(cls)}">${escapeHtml(label)}</span>`;
  }
  if (field === "active") {
    const active = value === true || value === "true";
    return `<span class="status status-${active ? "active" : "inactive"}">${active ? "Активен" : "Неактивен"}</span>`;
  }
  if (field === "role") return `<span class="role-pill">${escapeHtml(roleLabel(value))}</span>`;
  if (field === "text" || field === "description" || field === "notes") return escapeHtml(value || "—").slice(0,90) + (String(value || "").length > 90 ? "…" : "");
  return escapeHtml(value ?? "—");
}

function renderTable(key, rows, compact = false) {
  const config = resources[key];

  if (!rows.length) {
    return `<div class="empty-state">
      Пока нет записей.
      ${config.roles.includes(currentUser.role)
        ? "Нажмите «Добавить», чтобы создать первую."
        : ""}
    </div>`;
  }

  // ID всегда отображается первым столбцом.
  const columns = [
    ["id", "ID"],
    ...config.columns.filter(([field]) => field !== "id")
  ];

  const cols = compact
    ? columns.slice(0, 5)
    : columns;

  const canEdit = config.roles.includes(currentUser.role);

  return `
    <table>
      <thead>
        <tr>
          ${cols.map(([field, label]) =>
            `<th>${escapeHtml(label)}</th>`
          ).join("")}
          ${canEdit ? "<th>Действия</th>" : ""}
        </tr>
      </thead>
      <tbody>
        ${rows.map(row => {
          const cells = cols.map(([field], i) => `
            <td class="${i === 0 ? "cell-primary" : ""}">
              ${displayValue(key, field, row[field], row)}
            </td>
          `).join("");

          const actions = canEdit
            ? `<td>
                <div class="table-actions">
                  <button class="action-btn"
                    data-edit="${escapeHtml(row.id)}">
                    Изменить
                  </button>
                  ${key === "users"
                    ? `<button class="action-btn"
                        data-toggle="${escapeHtml(row.id)}"
                        data-active="${row.active ? "true" : "false"}">
                        ${row.active ? "Отключить" : "Включить"}
                      </button>`
                    : `<button class="action-btn"
                        data-delete="${escapeHtml(row.id)}">
                        Удалить
                      </button>`
                  }
                </div>
              </td>`
            : "";

          return `<tr>${cells}${actions}</tr>`;
        }).join("")}
      </tbody>
    </table>
  `;
}


function openEditor(key,record=null) {
  const config = resources[key];
  editingRecord = record ? {...record} : null;
  $("#dialog-title").textContent = record ? "Редактирование записи" : `Новый ${config.singular}`;
  $("#dialog-eyebrow").textContent = config.title.toUpperCase();
  $("#dialog-error").textContent = "";
  const fields = $("#dialog-fields");
  fields.innerHTML = config.fields.map(field => {
    const value = record?.[field.name] ?? field.default ?? "";
    const full = field.full ? " field-full" : "";
    if (field.type === "checkbox") return `<label class="${full}"><span>${escapeHtml(field.label)}</span><input name="${field.name}" type="checkbox" ${value ? "checked":""} style="width:auto;justify-self:start"></label>`;
    if (field.type === "textarea") return `<label class="${full}">${escapeHtml(field.label)}<textarea name="${field.name}" ${field.required?"required":""}>${escapeHtml(value)}</textarea></label>`;
    if (field.type === "select") return `<label class="${full}">${escapeHtml(field.label)}<select name="${field.name}" ${field.required?"required":""}>${field.options.map(([v,l])=>`<option value="${v}" ${value===v?"selected":""}>${l}</option>`).join("")}</select></label>`;
    return `<label class="${full}">${escapeHtml(field.label)}<input name="${field.name}" type="${field.type||"text"}" value="${escapeHtml(value)}" placeholder="${escapeHtml(field.placeholder||"")}" ${field.required?"required":""} ${record && field.name==="password"?"":" "}></label>`;
  }).join("");
  if (key === "tasks") {
    fields.insertAdjacentHTML("beforeend",`<label class="field-full">Статус<select name="status">${["CREATED","ASSIGNED","IN_PROGRESS","ON_REVIEW","REVISION_REQUIRED","ACCEPTED"].map(s=>`<option value="${s}" ${record?.status===s?"selected":""}>${STATUS_LABELS[s]}</option>`).join("")}</select></label>`);
  }
  if (key === "recordings") {
    fields.insertAdjacentHTML("beforeend",`<label class="field-full">Статус<select name="status">${["RECORDED","ACCEPTED","REVISION_REQUIRED"].map(s=>`<option value="${s}" ${record?.status===s?"selected":""}>${STATUS_LABELS[s]}</option>`).join("")}</select></label>`);
  }
  $("#entity-dialog").showModal();
  $("#entity-form").dataset.resource = key;
}
function collectForm(form,key) {
  const config = resources[key];
  const data = {};
  config.fields.forEach(field => {
    const el = form.elements[field.name];
    if (!el) return;
    if (field.type === "checkbox") data[field.name] = el.checked;
    else if (field.type === "number") data[field.name] = el.value === "" ? null : Number(el.value);
    else if (field.name === "dialogueLineIds") data[field.name] = el.value.split(",").map(x=>Number(x.trim())).filter(Number.isFinite);
    else data[field.name] = el.value.trim() === "" ? null : el.value.trim();
  });
  const status = form.elements.status;
  if (status) data.status = status.value;
  return data;
}
async function saveRecord(key,data) {
  const config = resources[key];
  if (key === "users") return api(config.path,{method:"POST",body:JSON.stringify(data)});
  const id = editingRecord?.id;
  const path = id ? `${config.path}/${id}` : config.path;
  return api(path,{method:id?"PUT":"POST",body:JSON.stringify(data)});
}
async function deleteRecord(key,id) {
  if (!confirm("Удалить выбранную запись? Это действие нельзя отменить.")) return;
  try {
    await api(`${resources[key].path}/${id}`,{method:"DELETE"});
    notify("Запись удалена.");
    renderResource(key);
  } catch(e) { notify(e.message,true); }
}
async function toggleUser(id,active) {
  try {
    await api(`/api/users/${id}/status?active=${!active}`,{method:"PATCH"});
    notify("Статус пользователя обновлён.");
    renderResource("users");
  } catch(e) { notify(e.message,true); }
}

const loginForm = $("#login-form");

if (loginForm) {
  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    // Сохраняем ссылку на форму до await:
    // после асинхронного запроса e.currentTarget уже может быть null.
    const formElement = e.currentTarget;
    const loginError = $("#login-error");
    if (loginError) loginError.textContent = "";

    const form = new FormData(formElement);
    const username = String(form.get("username") || "").trim();
    const password = String(form.get("password") || "");

    if (!username || !password) {
      if (loginError) loginError.textContent = "Введите логин и пароль.";
      return;
    }

    try {
      const result = await api("/api/auth/login", {
        method: "POST",
        body: JSON.stringify({ username, password })
      });

      if (!result?.token) {
        throw new Error("Сервер не вернул JWT-токен.");
      }

      const user = {
        username: result.username || username,
        role: result.role
      };

      if (!user.role) {
        throw new Error("Сервер не вернул роль пользователя.");
      }

      localStorage.setItem(TOKEN_KEY, result.token);
      localStorage.setItem(USER_KEY, JSON.stringify(user));
      currentUser = user;

      // Используем сохранённую ссылку, а не e.currentTarget после await.
      formElement.reset();
      showApp();
    } catch (err) {
      if (loginError) {
        loginError.textContent = err.message || "Не удалось выполнить вход.";
      } else {
        notify(err.message || "Не удалось выполнить вход.", true);
      }
    }
  });
} else {
  console.error('Не найдена форма авторизации с id="login-form".');
}
$("#logout-button").addEventListener("click",()=>logout());
$("#dialog-close").addEventListener("click",()=>$("#entity-dialog").close());
$("#dialog-cancel").addEventListener("click",()=>$("#entity-dialog").close());
$("#entity-form").addEventListener("submit",async e=>{
  e.preventDefault();
  const key = e.currentTarget.dataset.resource;
  const data = collectForm(e.currentTarget,key);
  try {
    await saveRecord(key,data);
    $("#entity-dialog").close();
    notify(editingRecord ? "Изменения сохранены." : "Запись создана.");
    editingRecord = null;
    renderResource(key);
  } catch(err) { $("#dialog-error").textContent = err.message; }
});
$("#page-content").addEventListener("click",e=>{
  const edit = e.target.closest("[data-edit]");
  const del = e.target.closest("[data-delete]");
  const toggle = e.target.closest("[data-toggle]");
  if (edit) {
    const record = currentRows.find(r=>String(r.id)===edit.dataset.edit);
    if (record) openEditor(currentPage,record);
  } else if (del) deleteRecord(currentPage,del.dataset.delete);
  else if (toggle) toggleUser(toggle.dataset.toggle,toggle.dataset.active==="true");
});

(function init() {
  try {
    const saved = JSON.parse(localStorage.getItem(USER_KEY) || "null");
    if (token() && saved?.username && saved?.role) {
      currentUser = saved;
      showApp();
      return;
    }
  } catch {}
  showLogin();
})();