document.addEventListener("DOMContentLoaded", () => {
    const fileInput = document.getElementById("fileInput");
    const fileInfo = document.getElementById("fileInfo");

    fileInput.addEventListener("change", () => {
        const file = fileInput.files[0];
        if (file) {
            fileInfo.textContent = `Name: ${file.name}
Size: ${file.size} bytes
Type: ${file.type}`;
        } else {
            fileInfo.textContent = "None";
        }
    });
});

async function handleUpload() {
    const fileInput = document.getElementById("fileInput");
    const file = fileInput.files[0];

    if (!file) {
        alert("Please select a file first.");
        return;
    }

    const formData = new FormData();
    formData.append("file", file);

    try {
        const response = await fetch("/documents/upload", {
            method: "POST",
            body: formData
        });

        const result = await response.json();
        document.getElementById("serverResponse").textContent =
            JSON.stringify(result, null, 2);
    } catch (error) {
        document.getElementById("serverResponse").textContent =
            "Upload failed: " + error;
    }
}
