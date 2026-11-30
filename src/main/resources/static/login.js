async function initializeLogin() {

    try {

        const response = await fetch("/api/csrf");

        const data = await response.json();

        document.getElementById("csrfToken").value =
            data.token;

    } catch (error) {

        document.getElementById("message").textContent =
            "Unable to connect to server.";

    }

}

const params = new URLSearchParams(
    window.location.search
);

if (params.has("error")) {

    document.getElementById("message").textContent =
        "Invalid username or password!";

}

if (params.has("logout")) {

    document.getElementById("message").textContent =
        "You have logged out successfully.";

}

initializeLogin();