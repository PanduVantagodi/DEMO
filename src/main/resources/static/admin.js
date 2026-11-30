const API = "/api/v1/products";

let csrfToken = "";


// GET CSRF TOKEN

async function initializeAdmin() {

    try {

        const response = await fetch("/api/csrf");

        if (!response.ok) {
            throw new Error("Unable to get security token");
        }

        const data = await response.json();

        csrfToken = data.token;

        document.getElementById("logoutCsrf").value =
            csrfToken;

        await loadProducts();

        await loadSummary();

    } catch (error) {

        alert("Please login again.");

        window.location.href = "admin-login.html";

    }

}


// COMMON REQUEST HEADERS

function secureHeaders(json = false) {

    const headers = {
        "X-CSRF-TOKEN": csrfToken
    };

    if (json) {
        headers["Content-Type"] = "application/json";
    }

    return headers;
}


// LOAD ALL PRODUCTS

async function loadProducts() {

    const response = await fetch(API);

    if (response.status === 401 ||
        response.status === 403) {

        window.location.href = "admin-login.html";

        return;
    }

    const products = await response.json();

    displayProducts(products);

}


// DISPLAY PRODUCTS

function displayProducts(products) {

    const table =
        document.getElementById("productTable");

    table.innerHTML = "";

    products.forEach(product => {

        const row = document.createElement("tr");

        const values = [
            product.productId,
            product.productName,
            product.category,
            product.price,
            product.quantity
        ];

        values.forEach(value => {

            const cell = document.createElement("td");

            cell.textContent = value;

            row.appendChild(cell);

        });

        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");

        editButton.textContent = "Edit";

        editButton.className = "btn btn-warning btn-sm me-2";

        editButton.onclick = () => editProduct(product.productId);

        const deleteButton = document.createElement("button");

        deleteButton.textContent = "Delete";

        deleteButton.className = "btn btn-danger btn-sm";

        deleteButton.onclick = () => deleteProduct(product.productId);

        actionCell.appendChild(editButton);

        actionCell.appendChild(deleteButton);

        row.appendChild(actionCell);

        if (product.quantity < 5) {

            row.classList.add("table-danger");

        }

        table.appendChild(row);

    });

}


// SEARCH PRODUCT

async function searchProducts() {

    const name =
        document.getElementById("searchName").value.trim();

    const response = await fetch(
        API + "/search?name=" + encodeURIComponent(name)
    );

    if (!response.ok) {
        alert("Search failed.");
        return;
    }

    const products = await response.json();

    displayProducts(products);

}


// FILTER CATEGORY

async function filterCategory() {

    const category =
        document.getElementById("searchCategory").value.trim();

    const response = await fetch(
        API + "/reports/category?category=" +
        encodeURIComponent(category)
    );

    if (!response.ok) {
        alert("Category filter failed.");
        return;
    }

    const products = await response.json();

    displayProducts(products);

}


// FILTER PRICE

async function filterPrice() {

    const price =
        document.getElementById("minPrice").value;

    if (price === "" || Number(price) <= 0) {

        alert("Enter a valid minimum price.");

        return;
    }

    const response = await fetch(
        API + "/reports/price?minPrice=" +
        encodeURIComponent(price)
    );

    if (!response.ok) {
        alert("Price filter failed.");
        return;
    }

    const products = await response.json();

    displayProducts(products);

}


// DELETE PRODUCT

async function deleteProduct(id) {

    if (!confirm("Are you sure you want to delete this product?")) {

        return;

    }

    const response = await fetch(
        API + "/" + id,
        {
            method: "DELETE",
            headers: secureHeaders()
        }
    );

    if (response.ok) {

        alert("Product deleted successfully!");

        await loadProducts();

        await loadSummary();

    } else {

        alert("Unable to delete product.");

    }

}


// EDIT PRODUCT

async function editProduct(id) {

    const response = await fetch(API + "/" + id);

    if (!response.ok) {

        alert("Unable to load product.");

        return;

    }

    const product = await response.json();

    const name = prompt(
        "Enter Product Name:",
        product.productName
    );

    if (name === null) return;

    const category = prompt(
        "Enter Category:",
        product.category
    );

    if (category === null) return;

    const price = prompt(
        "Enter Price:",
        product.price
    );

    if (price === null) return;

    const quantity = prompt(
        "Enter Quantity:",
        product.quantity
    );

    if (quantity === null) return;

    const updatedProduct = {

        productName: name.trim(),

        category: category.trim(),

        price: Number(price),

        quantity: Number(quantity)

    };

    const result = await fetch(
        API + "/" + id,
        {
            method: "PUT",

            headers: secureHeaders(true),

            body: JSON.stringify(updatedProduct)
        }
    );

    if (result.ok) {

        alert("Product updated successfully!");

        await loadProducts();

        await loadSummary();

    } else {

        alert("Update failed. Check product details.");

    }

}


// TOP STOCK

async function loadTopStock() {

    const response = await fetch(
        API + "/reports/top-stock?limit=5"
    );

    if (!response.ok) {
        alert("Unable to load top stock.");
        return;
    }

    const products = await response.json();

    displayProducts(products);

}


// DASHBOARD SUMMARY

async function loadSummary() {

    const response = await fetch(
        API + "/reports/summary"
    );

    if (!response.ok) {
        return;
    }

    const data = await response.json();

    document.getElementById("totalProducts").textContent =
        data.totalProducts;

    document.getElementById("lowStock").textContent =
        data.lowStock;

}


// START DASHBOARD

initializeAdmin();