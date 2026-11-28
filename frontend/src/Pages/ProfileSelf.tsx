import React, { useEffect, useState } from "react";
import userService from "../services/userService";
import { getEvaluations as getPassengerEvaluations } from "../services/evalPassengerService";
import { getEvaluations as getDriverEvaluations } from "../services/evalDriverService";

import ProfilePicture from "../components/ProfilePicture";
import ProfileForm from "../components/ProfileForm";
import ProfileEvaluations from "../components/ProfileEvaluations";
import Experience from "../components/Experience";
import VehicleForm from "../components/VehicleForm.tsx";
import VehicleList from "../components/VehicleList";

import defaultProfileImage from "../assets/default-profile.png";
import axios from "axios";
import {Vehicle} from "../types/OfferTypes.tsx";

const ProfileSelf: React.FC = () => {
    const [userData, setUserData] = useState<any>(null);
    const [originalData, setOriginalData] = useState<any>(null);
    const [editing, setEditing] = useState(false);
    const [errors, setErrors] = useState<Record<string, string>>({});
    const [loading, setLoading] = useState(true);
    const [showVehicleForm, setShowVehicleForm] = useState(false);
    const [passengerEvaluations, setPassengerEvaluations] = useState<any[]>([]);
    const [driverEvaluations, setDriverEvaluations] = useState<any[]>([]);
    const [vehicles, setVehicles] = useState<Vehicle[]>([]);

    useEffect(() => {
        fetchUserData();
        fetchEvaluations();
        fetchVehicles();
    }, []);

    const fetchUserData = async () => {
        const token = localStorage.getItem("token");
        if (!token) return;
        try {
            const { data } = await userService.readUserPrivate(token);

            try {
                const pictureResponse = await userService.getPicturePrivate(token);
                const imageUrl = URL.createObjectURL(pictureResponse.data);
                setUserData({ ...data, profilePicture: imageUrl });
                setOriginalData({ ...data, profilePicture: imageUrl });
            } catch {
                console.warn("Kein Profilbild gefunden, Standardbild wird verwendet.");
                setUserData({ ...data, profilePicture: defaultProfileImage });
                setOriginalData({ ...data, profilePicture: defaultProfileImage });
            }
        } catch (err) {
            setErrors({ global: "Fehler beim Abrufen der Nutzerdaten." });
        } finally {
            setLoading(false);
        }
    };

    const fetchEvaluations = async () => {
        try {
            setPassengerEvaluations(await getPassengerEvaluations());
            setDriverEvaluations(await getDriverEvaluations());
        } catch (err: any) {
            console.error("Fehler beim Abrufen der Bewertungen:", err.response?.data?.message);
        }
    };

    const fetchVehicles = () => {
        const token = localStorage.getItem("token");
        if (!token) {
            return;
        }
        axios
            .get("https://localhost:8443/private/vehicle", {
                headers: { Authorization: `Bearer ${token}` },
            })
            .then((response) => {
                setVehicles(response.data);
            })
            .catch((err) => {
                console.error("Fehler beim Laden der Fahrzeugdaten", err);
            });
    };

    const handleSave = async () => {
        const token = localStorage.getItem("token");
        if (!token || !userData) {
            setErrors({ global: "Fehler bei der Authentifizierung." });
            return;
        }

        try {
            const { data: updatedData } = await userService.updateUser(token, userData);

            setUserData((prev: any) => ({
                ...updatedData,
                profilePicture: prev.profilePicture,
            }));
            setOriginalData((prev: any) => ({
                ...updatedData,
                profilePicture: prev.profilePicture,
            }));

            setEditing(false);
            setErrors({});
        } catch (err: any) {
            if (err.response?.data?.errors) {
                setErrors(err.response.data.errors);
            } else {
                setErrors({ global: "Fehler beim Speichern der Daten." });
            }
        }
    };

    const handleCancel = () => {
        if (originalData) {
            setUserData((prev: any) => ({
                ...originalData,
                profilePicture: prev.profilePicture,
            }));
        }
        setEditing(false);
        setErrors({});
    };

    if (loading) return <div>Lade Nutzerdaten...</div>;
    if (!userData) return <div>Keine Nutzerdaten gefunden.</div>;

    return (
        <>
            <div className="container-fluid mt-4">
                <div className="card shadow-lg">
                    <div className="card-header bg-dark text-white text-center">
                        <h2>Profil</h2>
                    </div>
                    <div className="card-body">

                        <ProfilePicture
                            profilePicture={userData.profilePicture}
                            setProfilePicture={(url) =>
                                setUserData((prev: any) => ({ ...prev, profilePicture: url }))
                            }
                        />

                        <ProfileForm
                            userData={userData}
                            errors={errors}
                            editing={editing}
                            setEditing={setEditing}
                            handleInputChange={(e) =>
                                setUserData({ ...userData, [e.target.name]: e.target.value })
                            }
                            handleSave={handleSave}
                            handleCancel={handleCancel}
                        />
                    </div>
                </div>

                <ProfileEvaluations
                    passengerEvaluations={passengerEvaluations}
                    driverEvaluations={driverEvaluations}
                />

                <Experience email={userData.email} />

                <button
                    className="btn btn-dark mt-4 ms-3"
                    onClick={() => setShowVehicleForm(!showVehicleForm)}
                >
                    {showVehicleForm ? "Fahrzeug-Erstellung verbergen" : "Neues Fahrzeug hinzufügen"}
                </button>

                {showVehicleForm && <VehicleForm onClose={() => setShowVehicleForm(false)} onVehicleAdded={fetchVehicles} />}
                <VehicleList vehicles={vehicles} refetch={fetchVehicles} />

            </div>
        </>
    );
};

export default ProfileSelf;
