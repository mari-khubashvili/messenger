
document.getElementById("registerForm").addEventListener("submit", async (e) => {
    e.preventDefault();


    const formData = new FormData(e.target);
        const data = new URLSearchParams(formData);

        try {
                const res = await fetch("./user", {
                    method: "POST",
                    headers: { "Content-Type": "application/x-www-form-urlencoded" },
                    body: data
                });

                const message = await res.text(); // Get the error message from the server

                if (res.status === 201) {
                    alert("Success: " + message);
                    e.target.reset();
                } else if (res.status === 409) {
                    alert("Error: That username is already taken.");
                } else if (res.status === 400) {
                    alert("Error: " + message);
                } else {
                    alert("Something went wrong on the server.");
                }
            } catch (err) {
                console.error("Fetch error:", err);
                alert("Could not connect to the server.");
            }
});

document.getElementById("messageForm").addEventListener("submit", async (e) => {
    e.preventDefault();


    const formData = new FormData(e.target);

    const message = formData.get("message");
    if (message && message.includes("\n")) {
        alert("Message cannot contain new line!");
        return;
    }

    const data = new URLSearchParams(formData);

    try {
        const res = await fetch("./message", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: data
        });

        const responseText = await res.text();

        if (res.status === 200) {
            alert("Success: " + responseText);
            e.target.reset();
        } else if (res.status === 400) {
            alert("Error: " + responseText);
        } else {
            alert("Something went wrong on the server.");
        }

    } catch (err) {
        console.error("Fetch error:", err);
        alert("Could not connect to the server.");
    }
});


document.getElementById("readMessage").addEventListener("submit", async (e) => {
    e.preventDefault();

    const formData = new FormData(e.target);
    const params = new URLSearchParams(formData);

    const res = await fetch("./message?" + params.toString());

    const messages = await res.json();

    const div = document.getElementById("messages");

    div.innerHTML = "";

    messages.forEach(m => {
        const p = document.createElement("p");
        p.textContent = m.message;
        div.appendChild(p);
    });

    e.target.reset();
});