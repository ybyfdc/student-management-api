const base = "/api/students";
const create = document.querySelector("#create");
const search = document.querySelector("#search");
const status = document.querySelector("#status");
const rows = document.querySelector("#rows");
const count = document.querySelector("#count");
const dialog = document.querySelector("#delete-dialog");
let pendingDelete;

async function request(path = "", options) {
  const response = await fetch(base + path, options);
  const body = response.status === 204 ? null : await response.json();
  if (!response.ok) {
    throw new Error(body?.message || "请求失败，请重试。");
  }
  return body;
}

function message(text, error = false) {
  status.textContent = text;
  status.classList.toggle("error", error);
}

function render(students, filtered = false) {
  rows.replaceChildren();
  count.textContent = (filtered ? "查询结果 " : "共 ") + students.length + " 条";
  if (!students.length) {
    const cell = rows.insertRow().insertCell();
    cell.colSpan = 4;
    cell.className = "empty";
    cell.textContent = "暂无学生记录";
  }
  for (const student of students) {
    const row = rows.insertRow();
    for (const value of [student.sid, student.name, student.major]) {
      row.insertCell().textContent = value;
    }
    const remove = document.createElement("button");
    remove.className = "delete";
    remove.textContent = "删除";
    remove.setAttribute("aria-label", "删除 " + student.sid);
    remove.addEventListener("click", () => {
      pendingDelete = student;
      document.querySelector("#delete-caption").textContent =
        "确认删除 " + student.name + "（学号 " + student.sid + "）？";
      dialog.returnValue = "";
      dialog.showModal();
    });
    row.insertCell().append(remove);
  }
}

async function showAll(text = "已显示全部学生。") {
  render(await request());
  message(text);
}

function useButton(button, action) {
  button.disabled = true;
  action().catch(error => message(error.message, true)).finally(() => { button.disabled = false; });
}

create.addEventListener("submit", event => {
  event.preventDefault();
  useButton(event.submitter, async () => {
    const payload = Object.fromEntries(new FormData(create));
    const student = await request("", {
      method: "POST",
      headers: {"Content-Type": "application/json"},
      body: JSON.stringify(payload)
    });
    create.reset();
    search.reset();
    await showAll("已添加 " + student.name + "（" + student.sid + "）。");
  });
});

search.addEventListener("submit", event => {
  event.preventDefault();
  useButton(event.submitter, async () => {
    const sid = new FormData(search).get("sid");
    try {
      const student = await request("/" + encodeURIComponent(sid));
      render([student], true);
      message("已找到学号 " + student.sid + " 的学生。");
    } catch (error) {
      render([], true);
      throw error;
    }
  });
});

document.querySelector("#show-all").addEventListener("click", event => {
  search.reset();
  useButton(event.currentTarget, () => showAll());
});

dialog.addEventListener("close", () => {
  const student = pendingDelete;
  pendingDelete = undefined;
  if (dialog.returnValue !== "delete") return;
  request("/" + encodeURIComponent(student.sid), {method: "DELETE"})
    .then(() => { search.reset(); return showAll("已删除 " + student.name + "（" + student.sid + "）。"); })
    .catch(error => message(error.message, true));
});

showAll().catch(error => message(error.message, true));
