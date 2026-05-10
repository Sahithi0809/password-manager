function login() {
    let username = document.getElementById("username").value;
    let password = document.getElementById("password").value;

    if (!username || !password) {
        alert("Enter details");
        return;
    }

    fetch("http://localhost:8081/login", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: `username=${encodeURIComponent(username)}&password=${encodeURIComponent(password)}`
    })
    .then(response => response.text())
    .then(data => {
        alert(data);

        if (data.includes("SUCCESS")) { // 🔥 fixed case
            localStorage.setItem("username", username);
            window.location.href = "dashboard.html";
        }
    })
    .catch(error => {
        alert("Server not reachable");
        console.error(error);
    });
}