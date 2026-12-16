
document.addEventListener("DOMContentLoaded", () => {

    // ==========================================
    // HOSPITAL MANAGEMENT ELEMENTS
    // ==========================================

    const tableBody = document.getElementById("admin-hospital-table-body");
    const searchInput = document.getElementById("admin-hospital-search");
    const statusFilter = document.getElementById("admin-hospital-status-filter");

    const totalCount = document.getElementById("admin-total-hospitals");
    const activeCount = document.getElementById("admin-active-hospitals");
    const inactiveCount = document.getElementById("admin-inactive-hospitals");
    const visibleCount = document.getElementById("admin-visible-hospital-count");

    const addButton = document.getElementById("admin-add-hospital-btn");
    const addModal = document.getElementById("admin-add-hospital-modal");
    const closeButton = document.getElementById("close-add-hospital-modal");
    const addForm = document.getElementById("admin-add-hospital-form");
    const noHospitalsMessage = document.getElementById("admin-no-hospitals-message");

    let hospitals = [];

    // ==========================================
    // LOAD ALL HOSPITALS
    // ==========================================

    async function loadHospitals() {

        try {

            const response = await fetch("/api/hospitals/admin/all");

            if (!response.ok) {
                throw new Error("Unable to load hospital records.");
            }

            hospitals = await response.json();

            updateStatistics();
            displayHospitals();
            populateHospitalDropdown();

        } catch (error) {

            console.error("Hospital loading error:", error);

            tableBody.innerHTML = `
                <tr>
                    <td colspan="6">Unable to load hospital records.</td>
                </tr>
            `;

        }
    }

    // ==========================================
    // UPDATE HOSPITAL STATISTICS
    // ==========================================

    function updateStatistics() {

        const active = hospitals.filter(hospital => hospital.active).length;
        const inactive = hospitals.length - active;

        totalCount.textContent = hospitals.length;
        activeCount.textContent = active;
        inactiveCount.textContent = inactive;

    }

    // ==========================================
    // DISPLAY HOSPITALS
    // ==========================================

    function displayHospitals() {

        const searchText = searchInput.value.toLowerCase().trim();
        const selectedStatus = statusFilter.value;

        const filteredHospitals = hospitals.filter(hospital => {

            const matchesSearch =
                (hospital.hospitalName || "").toLowerCase().includes(searchText) ||
                (hospital.city || "").toLowerCase().includes(searchText);

            const matchesStatus =
                selectedStatus === "all" ||
                (selectedStatus === "active" && hospital.active) ||
                (selectedStatus === "inactive" && !hospital.active);

            return matchesSearch && matchesStatus;

        });

        tableBody.innerHTML = "";

        filteredHospitals.forEach(hospital => {

            const row = document.createElement("tr");

            const statusClass = hospital.active
                ? "patient-active-status"
                : "patient-inactive-status";

            const statusText = hospital.active ? "Active" : "Inactive";

            row.innerHTML = `
                <td>
                    <strong>${escapeHTML(hospital.hospitalName)}</strong>
                    <br>
                    <small>${escapeHTML(hospital.address || "")}</small>
                </td>

                <td>
                    ${escapeHTML(hospital.city || "")},
                    ${escapeHTML(hospital.state || "")}
                </td>

                <td>${escapeHTML(hospital.phoneNumber || "Not available")}</td>

                <td>₹${Number(hospital.consultationFee).toFixed(2)}</td>

                <td>
                    <span class="${statusClass}">${statusText}</span>
                </td>

                <td>
                    <button class="admin-toggle-hospital-status-btn"
                        data-id="${hospital.id}"
                        data-active="${!hospital.active}">
                        ${hospital.active ? "Deactivate" : "Activate"}
                    </button>
                </td>
            `;

            tableBody.appendChild(row);

        });

        visibleCount.textContent = `${filteredHospitals.length} hospitals`;

        noHospitalsMessage.style.display =
            filteredHospitals.length === 0 ? "block" : "none";

    }

    // ==========================================
    // ESCAPE HTML
    // ==========================================

    function escapeHTML(value) {

        return String(value).replace(/[&<>"']/g, character => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        })[character]);

    }

    // ==========================================
    // SEARCH AND FILTER HOSPITALS
    // ==========================================

    searchInput.addEventListener("input", displayHospitals);
    statusFilter.addEventListener("change", displayHospitals);

    // ==========================================
    // OPEN ADD HOSPITAL MODAL
    // ==========================================

    addButton.addEventListener("click", () => {
        addModal.style.display = "flex";
    });

    // ==========================================
    // CLOSE ADD HOSPITAL MODAL
    // ==========================================

    closeButton.addEventListener("click", () => {
        addModal.style.display = "none";
    });

    // ==========================================
    // REGISTER HOSPITAL
    // ==========================================

    addForm.addEventListener("submit", async event => {

        event.preventDefault();

        const hospital = {

            hospitalName: document.getElementById("new-hospital-name").value.trim(),
            address: document.getElementById("new-hospital-address").value.trim(),
            city: document.getElementById("new-hospital-city").value.trim(),
            state: document.getElementById("new-hospital-state").value.trim(),
            phoneNumber: document.getElementById("new-hospital-phone").value.trim(),
            consultationFee: Number(document.getElementById("new-hospital-fee").value),
            website: document.getElementById("new-hospital-website").value.trim()

        };

        if (!Number.isFinite(hospital.consultationFee) || hospital.consultationFee < 0) {
            alert("Please enter a valid consultation fee.");
            return;
        }

        try {

            const response = await fetch("/api/hospitals", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(hospital)

            });

            if (!response.ok) {
                throw new Error("Hospital registration failed.");
            }

            alert("Hospital registered successfully!");

            addForm.reset();
            addModal.style.display = "none";

            await loadHospitals();

        } catch (error) {

            console.error("Hospital registration error:", error);
            alert("Unable to register hospital. Please try again.");

        }

    });

    // ==========================================
    // ACTIVATE OR DEACTIVATE HOSPITAL
    // ==========================================

    tableBody.addEventListener("click", async event => {

        const button = event.target.closest(".admin-toggle-hospital-status-btn");

        if (!button) return;

        const hospitalId = button.dataset.id;
        const newStatus = button.dataset.active;

        const action = newStatus === "true" ? "activate" : "deactivate";

        if (!confirm(`Are you sure you want to ${action} this hospital?`)) {
            return;
        }

        try {

            const response = await fetch(
                `/api/hospitals/${hospitalId}/status?active=${newStatus}`,
                { method: "PUT" }
            );

            if (!response.ok) {
                throw new Error("Unable to update hospital status.");
            }

            alert(`Hospital ${action}d successfully.`);

            await loadHospitals();

        } catch (error) {

            console.error("Hospital status update error:", error);
            alert("Unable to update hospital status.");

        }

    });


    // ==========================================
    // HOSPITAL SERVICES MANAGEMENT
    // ==========================================

    const hospitalSelect = document.getElementById("admin-service-hospital-select");
    const serviceTableBody = document.getElementById("admin-hospital-services-table-body");
    const addServiceButton = document.getElementById("admin-add-service-btn");

    const noServicesMessage = document.getElementById(
        "admin-no-hospital-services-message"
    );

    const serviceModal = document.getElementById("admin-service-modal");
    const closeServiceModal = document.getElementById("close-admin-service-modal");
    const serviceForm = document.getElementById("admin-service-form");

    const serviceModalTitle = document.getElementById("admin-service-modal-title");

    const serviceNameInput = document.getElementById("admin-service-name");
    const serviceDescriptionInput = document.getElementById("admin-service-description");
    const servicePriceInput = document.getElementById("admin-service-price");

    let selectedHospitalId = "";
    let editingServiceId = null;
    let hospitalServices = [];

    // ==========================================
    // POPULATE HOSPITAL DROPDOWN
    // ==========================================

    function populateHospitalDropdown() {

        const previousSelection = hospitalSelect.value;

        hospitalSelect.innerHTML = `
            <option value="">Select a hospital</option>
        `;

        hospitals.forEach(hospital => {

            const option = document.createElement("option");

            option.value = hospital.id;
            option.textContent = hospital.hospitalName +
                (hospital.active ? "" : " (Inactive)");

            hospitalSelect.appendChild(option);

        });

        if (hospitals.some(hospital =>
            String(hospital.id) === previousSelection
        )) {
            hospitalSelect.value = previousSelection;
        }

        selectedHospitalId = hospitalSelect.value;

        addServiceButton.disabled = !selectedHospitalId;

        if (selectedHospitalId) {
            loadHospitalServices();
        } else {
            hospitalServices = [];
            displayHospitalServices();
        }

    }

    // ==========================================
    // LOAD ALL SERVICES OF SELECTED HOSPITAL
    // ==========================================

    async function loadHospitalServices() {

        selectedHospitalId = hospitalSelect.value;

        if (!selectedHospitalId) {

            hospitalServices = [];
            displayHospitalServices();
            return;

        }

        addServiceButton.disabled = false;

        serviceTableBody.innerHTML = `
            <tr>
                <td colspan="5">Loading hospital services...</td>
            </tr>
        `;

        try {

            const response = await fetch(
                `/api/hospitals/${selectedHospitalId}/services/admin/all`
            );

            if (!response.ok) {
                throw new Error("Unable to load hospital services.");
            }

            hospitalServices = await response.json();

            displayHospitalServices();

        } catch (error) {

            console.error("Hospital services loading error:", error);

            hospitalServices = [];

            serviceTableBody.innerHTML = `
                <tr>
                    <td colspan="5">Unable to load hospital services.</td>
                </tr>
            `;

            noServicesMessage.style.display = "none";

        }

    }

    // ==========================================
    // DISPLAY HOSPITAL SERVICES
    // ==========================================

    function displayHospitalServices() {

        serviceTableBody.innerHTML = "";

        if (!selectedHospitalId) {

            serviceTableBody.innerHTML = `
                <tr>
                    <td colspan="5">
                        Select a hospital to view its services.
                    </td>
                </tr>
            `;

            noServicesMessage.style.display = "none";
            addServiceButton.disabled = true;

            return;

        }

        if (hospitalServices.length === 0) {

            noServicesMessage.style.display = "block";

            serviceTableBody.innerHTML = `
                <tr>
                    <td colspan="5">No services registered.</td>
                </tr>
            `;

            return;

        }

        noServicesMessage.style.display = "none";

        hospitalServices.forEach(service => {

            const row = document.createElement("tr");

            const statusClass = service.active
                ? "patient-active-status"
                : "patient-inactive-status";

            const statusText = service.active ? "Active" : "Inactive";

            row.innerHTML = `
                <td>
                    <strong>${escapeHTML(service.serviceName)}</strong>
                </td>

                <td>
                    ${escapeHTML(service.description || "Not provided")}
                </td>

                <td>
                    ₹${Number(service.price).toFixed(2)}
                </td>

                <td>
                    <span class="${statusClass}">${statusText}</span>
                </td>

                <td>
                    <button
                        type="button"
                        class="admin-edit-service-btn"
                        data-id="${service.id}">
                        Edit
                    </button>

                    <button
                        type="button"
                        class="admin-toggle-service-status-btn"
                        data-id="${service.id}"
                        data-active="${!service.active}">
                        ${service.active ? "Deactivate" : "Activate"}
                    </button>
                </td>
            `;

            serviceTableBody.appendChild(row);

        });

    }

    // ==========================================
    // SELECT HOSPITAL
    // ==========================================

    hospitalSelect.addEventListener("change", () => {

        selectedHospitalId = hospitalSelect.value;

        loadHospitalServices();

    });

    // ==========================================
    // OPEN ADD SERVICE MODAL
    // ==========================================

    addServiceButton.addEventListener("click", () => {

        if (!selectedHospitalId) {
            alert("Please select a hospital first.");
            return;
        }

        editingServiceId = null;

        serviceForm.reset();

        serviceModalTitle.textContent = "Add Hospital Service";

        serviceModal.style.display = "flex";

    });

    // ==========================================
    // CLOSE SERVICE MODAL
    // ==========================================

    closeServiceModal.addEventListener("click", () => {

        serviceModal.style.display = "none";

    });

    // ==========================================
    // ADD OR EDIT SERVICE
    // ==========================================

    serviceForm.addEventListener("submit", async event => {

        event.preventDefault();

        if (!selectedHospitalId) {
            alert("Please select a hospital.");
            return;
        }

        const service = {

            serviceName: serviceNameInput.value.trim(),

            description: serviceDescriptionInput.value.trim(),

            price: Number(servicePriceInput.value)

        };

        if (!Number.isFinite(service.price) || service.price < 0) {
            alert("Please enter a valid service price.");
            return;
        }

        const isEditing = editingServiceId !== null;

        const url = isEditing
            ? `/api/hospitals/${selectedHospitalId}/services/${editingServiceId}`
            : `/api/hospitals/${selectedHospitalId}/services`;

        try {

            const response = await fetch(url, {

                method: isEditing ? "PUT" : "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(service)

            });

            if (!response.ok) {
                throw new Error("Unable to save hospital service.");
            }

            alert(
                isEditing
                    ? "Hospital service updated successfully!"
                    : "Hospital service added successfully!"
            );

            serviceForm.reset();

            serviceModal.style.display = "none";

            editingServiceId = null;

            await loadHospitalServices();

        } catch (error) {

            console.error("Hospital service saving error:", error);

            alert("Unable to save hospital service. Please try again.");

        }

    });

    // ==========================================
    // EDIT SERVICE
    // ==========================================

    serviceTableBody.addEventListener("click", event => {

        const button = event.target.closest(".admin-edit-service-btn");

        if (!button) return;

        const serviceId = Number(button.dataset.id);

        const service = hospitalServices.find(
            item => item.id === serviceId
        );

        if (!service) return;

        editingServiceId = service.id;

        serviceNameInput.value = service.serviceName || "";
        serviceDescriptionInput.value = service.description || "";
        servicePriceInput.value = service.price;

        serviceModalTitle.textContent = "Edit Hospital Service";

        serviceModal.style.display = "flex";

    });

    // ==========================================
    // ACTIVATE OR DEACTIVATE SERVICE
    // ==========================================

    serviceTableBody.addEventListener("click", async event => {

        const button = event.target.closest(
            ".admin-toggle-service-status-btn"
        );

        if (!button) return;

        const serviceId = button.dataset.id;
        const newStatus = button.dataset.active;

        const action = newStatus === "true" ? "activate" : "deactivate";

        if (!confirm(`Are you sure you want to ${action} this service?`)) {
            return;
        }

        try {

            const response = await fetch(
                `/api/hospitals/${selectedHospitalId}/services/${serviceId}/status?active=${newStatus}`,
                { method: "PUT" }
            );

            if (!response.ok) {
                throw new Error("Unable to update service status.");
            }

            alert(`Hospital service ${action}d successfully.`);

            await loadHospitalServices();

        } catch (error) {

            console.error("Hospital service status error:", error);

            alert("Unable to update hospital service status.");

        }

    });


    // ==========================================
    // INITIAL LOAD
    // ==========================================

    loadHospitals();

});
