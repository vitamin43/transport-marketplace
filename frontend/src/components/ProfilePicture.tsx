import React, { useState } from "react";
import defaultProfileImage from "../assets/default-profile.png";
import userService from "../services/userService";

interface ProfilePictureProps {
    profilePicture: string | undefined;
    setProfilePicture: (url: string) => void;
}

const ProfilePicture: React.FC<ProfilePictureProps> = ({ profilePicture, setProfilePicture }) => {
    const [hovered, setHovered] = useState(false);

    const handleImageUpload = async (event: React.ChangeEvent<HTMLInputElement>) => {
        const token = localStorage.getItem("token");
        if (!token) return;

        const file = event.target.files?.[0];
        if (!file) return;

        const formData = new FormData();
        formData.append("file", file);

        try {
            await userService.uploadPicture(token, formData);

            const pictureResponse = await userService.getPicturePrivate(token);
            const imageUrl = URL.createObjectURL(pictureResponse.data);
            setProfilePicture(imageUrl);
        } catch {
            console.error("Fehler beim Hochladen des Bildes.");
        }
    };

    return (
        <div className="text-center mb-4">
            <label
                className="position-relative d-inline-block"
                onMouseEnter={() => setHovered(true)}
                onMouseLeave={() => setHovered(false)}
            >
                <input
                    type="file"
                    accept="image/*"
                    style={{ display: "none" }}
                    onChange={handleImageUpload}
                />
                <img
                    src={profilePicture || defaultProfileImage}
                    alt="Profilbild"
                    className="rounded-circle mb-3"
                    style={{ width: "150px", height: "150px", cursor: "pointer" }}
                />
                {hovered && (
                    <div
                        className="position-absolute top-50 start-50 translate-middle"
                        style={{
                            backgroundColor: "rgba(0, 0, 0, 0.6)",
                            borderRadius: "50%",
                            padding: "10px",
                        }}
                    >
                        ✏️
                    </div>
                )}
            </label>
        </div>
    );
};

export default ProfilePicture;
