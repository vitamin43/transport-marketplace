import React, { useState } from "react";
import userService from "../services/userService";

const ImageUpload: React.FC = () => {
    const [selectedFile, setSelectedFile] = useState<File | null>(null);
    const [uploadStatus, setUploadStatus] = useState<string | null>(null);

    const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
        if (event.target.files && event.target.files[0]) {
            setSelectedFile(event.target.files[0]);
        }
    };

    const handleUpload = async () => {
        if (!selectedFile) {
            setUploadStatus("Bitte wählen Sie zuerst eine Datei aus.");
            return;
        }

        const token = localStorage.getItem("token");
        if (!token) {
            setUploadStatus("Kein Authentifizierungstoken gefunden.");
            return;
        }

        const formData = new FormData();
        formData.append("file", selectedFile);

        try {
            const response = await userService.uploadPicture(token,formData);
            setUploadStatus("Upload erfolgreich!");
            console.log("Serverantwort:", response.data);
        } catch (error: any) {
            setUploadStatus(`Fehler: ${error.response?.data?.message || error.message}`);
        }
    };

    return (
        <div>
            <h2>Profilbild hochladen</h2>
            <input type="file" accept="image/*" onChange={handleFileChange} /><br></br>
            <button className="btn btn-primary mt-2" onClick={handleUpload}>Hochladen</button>
            {uploadStatus && <p>{uploadStatus}</p>}
        </div>
    );
};

export default ImageUpload;
