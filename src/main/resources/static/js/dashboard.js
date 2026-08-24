requireAuth();

let accounts = [];
let selectedAccountId = null;

const customer = JSON.parse(localStorage.getItem("bankdemo_customer") || "{}");
document.getElementById("welcomeText").textContent = customer.email ? `Signed in as ${customer.email}` : "";

async function loadAccounts() {
  accounts = await apiRequest("/api/accounts");
  renderAccounts();

  if (accounts.length > 0 && !accounts.some((a) => a.id === selectedAccountId)) {
    selectAccount(accounts[0].id);
  } else if (accounts.length === 0) {
    selectedAccountId = null;
    renderHistory([]);
  }
}

function renderAccounts() {
  const grid = document.getElementById("accountsGrid");
  grid.innerHTML = "";

  if (accounts.length === 0) {
    grid.innerHTML = '<div class="muted">No accounts yet — create one to get started.</div>';
    return;
  }

  accounts.forEach((acct) => {
    const tile = document.createElement("div");
    tile.className = "account-tile" + (acct.id === selectedAccountId ? " selected" : "");
    tile.onclick = () => selectAccount(acct.id);
    tile.innerHTML = `
      <div class="type">${acct.accountType}</div>
      <div class="balance">${formatMoney(acct.balance)} ${acct.currency}</div>
      <div class="iban">${acct.accountNumber}</div>
    `;
    grid.appendChild(tile);
  });
}

function selectAccount(accountId) {
  selectedAccountId = accountId;
  renderAccounts();
  loadHistory(accountId);
}

async function loadHistory(accountId) {
  const account = accounts.find((a) => a.id === accountId);
  document.getElementById("historyAccountLabel").textContent = account ? `— ${account.accountNumber}` : "";

  const history = await apiRequest(`/api/transactions/account/${accountId}`);
  renderHistory(history, accountId);
}

function renderHistory(history, accountId) {
  const body = document.getElementById("historyBody");
  const emptyEl = document.getElementById("historyEmpty");
  body.innerHTML = "";

  if (!history || history.length === 0) {
    emptyEl.classList.remove("hidden");
    return;
  }
  emptyEl.classList.add("hidden");

  history.forEach((txn) => {
    const row = document.createElement("tr");
    row.innerHTML = `
      <td><span class="badge ${txn.type.toLowerCase()}">${txn.type}</span></td>
      <td>${txn.fromAccountId ?? "—"}</td>
      <td>${txn.toAccountId ?? "—"}</td>
      <td>${formatMoney(txn.amount)} ${txn.currency}</td>
      <td>${txn.status}</td>
      <td>${new Date(txn.createdAt).toLocaleString()}</td>
    `;
    body.appendChild(row);
  });
}

function formatMoney(value) {
  return Number(value).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function toggleNewAccountForm() {
  document.getElementById("newAccountCard").classList.toggle("hidden");
}

function showActionError(message) {
  document.getElementById("actionError").textContent = message || "";
}

document.getElementById("newAccountForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const errorEl = document.getElementById("newAccountError");
  errorEl.textContent = "";
  try {
    const newAccount = await apiRequest("/api/accounts", {
      method: "POST",
      body: JSON.stringify({
        accountType: document.getElementById("newAccountType").value,
        currency: document.getElementById("newAccountCurrency").value || "EUR",
      }),
    });
    document.getElementById("newAccountCard").classList.add("hidden");
    await loadAccounts();
    selectAccount(newAccount.id);
  } catch (err) {
    errorEl.textContent = err.message;
  }
});

document.getElementById("depositForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  showActionError("");
  if (!selectedAccountId) return showActionError("Select an account first");
  try {
    await apiRequest("/api/transactions/deposit", {
      method: "POST",
      body: JSON.stringify({
        accountId: selectedAccountId,
        amount: Number(document.getElementById("depositAmount").value),
      }),
    });
    document.getElementById("depositForm").reset();
    await loadAccounts();
    await loadHistory(selectedAccountId);
  } catch (err) {
    showActionError(err.message);
  }
});

document.getElementById("withdrawForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  showActionError("");
  if (!selectedAccountId) return showActionError("Select an account first");
  try {
    await apiRequest("/api/transactions/withdraw", {
      method: "POST",
      body: JSON.stringify({
        accountId: selectedAccountId,
        amount: Number(document.getElementById("withdrawAmount").value),
      }),
    });
    document.getElementById("withdrawForm").reset();
    await loadAccounts();
    await loadHistory(selectedAccountId);
  } catch (err) {
    showActionError(err.message);
  }
});

document.getElementById("transferForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  showActionError("");
  if (!selectedAccountId) return showActionError("Select a source account first");
  try {
    await apiRequest("/api/transactions/transfer", {
      method: "POST",
      body: JSON.stringify({
        fromAccountId: selectedAccountId,
        toAccountId: Number(document.getElementById("transferToId").value),
        amount: Number(document.getElementById("transferAmount").value),
      }),
    });
    document.getElementById("transferForm").reset();
    await loadAccounts();
    await loadHistory(selectedAccountId);
  } catch (err) {
    showActionError(err.message);
  }
});

loadAccounts();
