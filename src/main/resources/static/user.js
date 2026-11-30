document.addEventListener("DOMContentLoaded", function () {

    const form = document.getElementById("productForm");

    if (!form) {
        console.error("Product form not found!");
        return;
    }

    form.addEventListener("submit", async function (event) {
        event.preventDefault();

        try {
            // Get CSRF token
            const csrfResponse = await fetch("/api/csrf", {
                method: "GET",
                credentials: "same-origin"
            });

            if (!csrfResponse.ok) {
                throw new Error("Unable to get CSRF token.");
            }

            const csrf = await csrfResponse.json();

            // Get form values
            const product = {
                productName: document.getElementById("productName").value.trim(),
                category: document.getElementById("category").value.trim(),
                price: Number(document.getElementById("price").value),
                quantity: Number(document.getElementById("quantity").value)
            };

            // Submit product
            const response = await fetch("/api/v1/products", {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Content-Type": "application/json",
                    [csrf.headerName]: csrf.token
                },
                body: JSON.stringify(product)
            });

            if (response.ok) {
                alert("Product added successfully!");
                form.reset();
            } else {
                const errorText = await response.text();
                alert("Failed to add product: " + errorText);
            }

        } catch (error) {
            console.error("Error:", error);
            alert(error.message);
        }
    });
});