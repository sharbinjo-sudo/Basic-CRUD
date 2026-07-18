const API_URL = "http://localhost:8080/api/students";

const studentForm = document.getElementById("studentForm");
const studentIdInput = document.getElementById("studentId");
const studentNameInput = document.getElementById("studentName");
const dobInput = document.getElementById("dob");
const emailInput = document.getElementById("email");
const studentClassInput = document.getElementById("studentClass");

const studentTableBody =
    document.getElementById("studentTableBody");

const submitButton =
    document.getElementById("submitButton");

const cancelButton =
    document.getElementById("cancelButton");

const message =
    document.getElementById("message");

const searchForm =
    document.getElementById("searchForm");

const searchStudentIdInput =
    document.getElementById("searchStudentId");
    searchStudentIdInput.addEventListener("input", function () {
    this.value = this.value.replace(/[^0-9]/g, "");
});

const clearSearchButton =
    document.getElementById("clearSearchButton");

const searchResult =
    document.getElementById("searchResult");

let students = [];
let originalStudent = null;

document.addEventListener("DOMContentLoaded", loadStudents);

studentForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const student = getFormData();

    const validationError = validateStudent(student);

    if (validationError) {
        showMessage(validationError, "error");
        return;
    }

    const studentId = studentIdInput.value;

    if (studentId) {
        await updateStudent(studentId, student);
    } else {
        await createStudent(student);
    }
});

studentTableBody.addEventListener("click", function (event) {
    const button = event.target.closest("button");

    if (!button) {
        return;
    }

    const action = button.dataset.action;
    const studentId = button.dataset.id;

    if (action === "edit") {
        startEdit(studentId);
    }

    if (action === "delete") {
        deleteStudent(studentId);
    }
});

cancelButton.addEventListener("click", resetForm);

async function loadStudents() {
    try {
        studentTableBody.innerHTML = `
            <tr>
                <td colspan="6">Loading students...</td>
            </tr>
        `;

        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error(
                `Unable to load students. Status: ${response.status}`
            );
        }

        students = await response.json();

        displayStudents();
    } catch (error) {
        console.error(error);

        studentTableBody.innerHTML = `
            <tr>
                <td colspan="6">
                    Unable to connect to the backend.
                </td>
            </tr>
        `;

        showMessage(
            "Backend connection failed.",
            "error"
        );
    }
}

function displayStudents() {
    studentTableBody.innerHTML = "";

    if (!Array.isArray(students) || students.length === 0) {
        studentTableBody.innerHTML = `
            <tr>
                <td colspan="6">No students found.</td>
            </tr>
        `;

        return;
    }

    students.forEach((student) => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${escapeHtml(student.id)}</td>

            <td>${escapeHtml(student.name)}</td>

            <td>${formatDate(student.dob)}</td>

            <td>${escapeHtml(student.email)}</td>

            <td>
                Class ${escapeHtml(student.studentClass)}
            </td>

            <td>
                <div class="action-buttons">

                    <button
                        type="button"
                        class="edit-button"
                        data-action="edit"
                        data-id="${escapeHtml(student.id)}"
                    >
                        Edit
                    </button>

                    <button
                        type="button"
                        class="delete-button"
                        data-action="delete"
                        data-id="${escapeHtml(student.id)}"
                    >
                        Delete
                    </button>

                </div>
            </td>
        `;

        studentTableBody.appendChild(row);
    });
}

function getFormData() {
    return {
        name: studentNameInput.value.trim(),
        dob: dobInput.value,
        email: emailInput.value.trim(),
        studentClass: Number(studentClassInput.value)
    };
}

function validateStudent(student) {
    if (!student.name) {
        return "Student name is required.";
    }

    if (student.name.length < 2) {
        return "Student name must contain at least 2 characters.";
    }

    if (!student.dob) {
        return "Date of birth is required.";
    }

    const selectedDate = new Date(student.dob);
    const today = new Date();

    if (selectedDate > today) {
        return "Date of birth cannot be in the future.";
    }

    if (!student.email) {
        return "Email is required.";
    }

    if (
        !Number.isInteger(student.studentClass) ||
        student.studentClass < 1 ||
        student.studentClass > 12
    ) {
        return "Class must be between 1 and 12.";
    }

    return null;
}

async function createStudent(student) {
    try {
        const response = await fetch(API_URL, {
            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(student)
        });

        if (!response.ok) {
            const errorText = await response.text();

            throw new Error(
                errorText || `Create failed: ${response.status}`
            );
        }

        resetForm();

        showMessage(
            "Student added successfully.",
            "success"
        );

        await loadStudents();
    } catch (error) {
        console.error(error);

        showMessage(
            error.message || "Unable to add student.",
            "error"
        );
    }
}

function startEdit(studentId) {
    const student = students.find(
        (item) => String(item.id) === String(studentId)
    );

    if (!student) {
        showMessage("Student not found.", "error");
        return;
    }

    originalStudent = {
        id: student.id,
        name: student.name,
        dob: student.dob.split("T")[0],
        email: student.email,
        studentClass: Number(student.studentClass)
    };

    studentIdInput.value = student.id;
    studentNameInput.value = student.name;
    dobInput.value = student.dob.split("T")[0];
    emailInput.value = student.email;
    studentClassInput.value = student.studentClass;

    submitButton.textContent = "Update Student";
    cancelButton.hidden = false;

    studentNameInput.focus();

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });

    showMessage(
        "Edit the details and click Update Student.",
        "info"
    );
}

function getChangedFields(updatedStudent) {
    const changes = {};

    if (!originalStudent) {
        return updatedStudent;
    }

    if (updatedStudent.name !== originalStudent.name) {
        changes.name = updatedStudent.name;
    }

    if (updatedStudent.dob !== originalStudent.dob) {
        changes.dob = updatedStudent.dob;
    }

    if (updatedStudent.email !== originalStudent.email) {
        changes.email = updatedStudent.email;
    }

    if (
        updatedStudent.studentClass !==
        originalStudent.studentClass
    ) {
        changes.studentClass = updatedStudent.studentClass;
    }

    return changes;
}

async function updateStudent(studentId, updatedStudent) {
    const changes = getChangedFields(updatedStudent);

    if (Object.keys(changes).length === 0) {
        showMessage(
            "You have not changed any details.",
            "info"
        );

        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/${encodeURIComponent(studentId)}`,
            {
                method: "PATCH",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(changes)
            }
        );

        if (!response.ok) {
            const errorText = await response.text();

            throw new Error(
                errorText || `Update failed: ${response.status}`
            );
        }

        resetForm();

        showMessage(
            "Student updated successfully.",
            "success"
        );

        await loadStudents();
    } catch (error) {
        console.error(error);

        showMessage(
            error.message || "Unable to update student.",
            "error"
        );
    }
}

async function deleteStudent(studentId) {
    const confirmed = confirm(
        "Are you sure you want to delete this student?"
    );

    if (!confirmed) {
        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/${encodeURIComponent(studentId)}`,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            const errorText = await response.text();

            throw new Error(
                errorText || `Delete failed: ${response.status}`
            );
        }

        if (String(studentIdInput.value) === String(studentId)) {
            resetForm();
        }

        showMessage(
            "Student deleted successfully.",
            "success"
        );

        await loadStudents();
    } catch (error) {
        console.error(error);

        showMessage(
            error.message || "Unable to delete student.",
            "error"
        );
    }
}

function formatDate(dateString) {
    if (!dateString) {
        return "";
    }

    const datePart = dateString.split("T")[0];

    const [year, month, day] = datePart.split("-");

    if (!year || !month || !day) {
        return dateString;
    }

    return `${day}-${month}-${year}`;
}

function resetForm() {
    studentForm.reset();

    studentIdInput.value = "";

    originalStudent = null;

    submitButton.textContent = "Add Student";

    cancelButton.hidden = true;
}

function showMessage(text, type) {
    message.textContent = text;
    message.className = type;

    setTimeout(() => {
        message.textContent = "";
        message.className = "";
    }, 3500);
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

searchForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const studentId = searchStudentIdInput.value.trim();

    if (!studentId || Number(studentId) < 1) {
        displaySearchError("Enter a valid student ID.");
        return;
    }

    await searchStudentById(studentId);
});

clearSearchButton.addEventListener("click", function () {
    searchStudentIdInput.value = "";
    searchResult.innerHTML = "";
    searchStudentIdInput.focus();
});

async function searchStudentById(studentId) {
    try {
        searchResult.innerHTML = `
            <p class="search-loading">
                Searching student...
            </p>
        `;

        const response = await fetch(
            `${API_URL}/${encodeURIComponent(studentId)}`
        );

        if (response.status === 404) {
            displaySearchError(
                `No student found with ID ${studentId}.`
            );
            return;
        }

        if (!response.ok) {
            throw new Error(
                `Search failed. Status: ${response.status}`
            );
        }

        const student = await response.json();

        displaySearchedStudent(student);
    } catch (error) {
        console.error(error);

        displaySearchError(
            "Unable to search student. Check whether the backend is running."
        );
    }
}

function displaySearchedStudent(student) {
    searchResult.innerHTML = `
        <div class="student-details">
            <h3>Student Details</h3>

            <p>
                <strong>Student ID:</strong>
                ${escapeHtml(student.id)}
            </p>

            <p>
                <strong>Name:</strong>
                ${escapeHtml(student.name)}
            </p>

            <p>
                <strong>Date of Birth:</strong>
                ${formatDate(student.dob)}
            </p>

            <p>
                <strong>Email:</strong>
                ${escapeHtml(student.email)}
            </p>

            <p>
                <strong>Class:</strong>
                Class ${escapeHtml(student.studentClass)}
            </p>
        </div>
    `;
}

function displaySearchError(errorMessage) {
    searchResult.innerHTML = `
        <div class="search-error">
            ${escapeHtml(errorMessage)}
        </div>
    `;
}
