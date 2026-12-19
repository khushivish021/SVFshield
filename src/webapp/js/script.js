
document.getElementById("loginForm")
    .addEventListener("submit", function(event) {

        event.preventDefault();

        const username =
            document.getElementById("username").value;

        const password =
            document.getElementById("password").value;

        document.getElementById("message").textContent =
            "Login form submitted. Backend connection is next.";

    });
