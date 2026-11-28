import React, { useEffect, useState } from "react";
import defaultProfileImage from "../assets/default-profile.png";
import publicUserService from "../services/publicUserService";

interface PublicProfilePictureProps {
    email: string;
}

const PublicProfilePicture: React.FC<PublicProfilePictureProps> = ({ email }) => {
    const [profilePicture, setProfilePicture] = useState<string>(defaultProfileImage);

    useEffect(() => {
        publicUserService.getPicturePublic(email)
            .then(response => {
                const imageUrl = URL.createObjectURL(response.data);
                setProfilePicture(imageUrl);
            })
            .catch(err => {
                console.warn("Kein öffentliches Profilbild gefunden, Standardbild wird verwendet.", err);
                setProfilePicture(defaultProfileImage);
            });
    }, [email]);

    return (
        <div className="text-center mb-4">
            <img
                src={profilePicture}
                alt="Profilbild"
                className="rounded-circle mb-3"
                style={{ width: "150px", height: "150px" }}
            />
        </div>
    );
};

export default PublicProfilePicture;
