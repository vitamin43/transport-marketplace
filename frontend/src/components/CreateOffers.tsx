import React, {useEffect, useState} from "react";
import axios from "axios";
import CreateLocation from "../components/Location.tsx";
import { useNavigate } from "react-router-dom";

const CreateOffer: React.FC = () => {
    const [startLocation, setStartLocation] = useState<string>("");
    const [endLocation, setEndLocation] = useState<string>("");
    const [zwischenstopps, setZwischenstopps] = useState<string>(""); // Optional
    const [vehicleId, setVehicleId] = useState<string>("");
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        negotiable: false,
        pricePeople: 0,
        priceCargoPerVolume: 0,
        restrictions: "",
        remainingCapacityPeople: 0,
        remainingCapacityWeight: 0,
        remainingVolume: 0,
        startDate: '',
        endDate: '',
    });
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);
    const token = localStorage.getItem("token");
    const [locationsCreated, setLocationsCreated ] = useState(false);
    const [vehicles, setVehicles] = useState<any[]>([]);
    const [vehicleSelected, setVehicleSelected] = useState<boolean>(false);
    const [noVehicles, setNoVehicles] = useState<boolean>(false);
    const [vehiclesChecked, setVehiclesChecked] = useState<boolean>(false);

    const handleInputChange = (e: React.ChangeEvent<HTMLSelectElement | HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormData((prevData) => ({
            ...prevData,
            [name]: name === "negotiable" ? value === "true" : value, // Handle boolean for negotiable
        }));
    };

    const handleCreateOffer = async () => {
        try {
            setError(null);
            setSuccess(null);

            // Validate start and end location
            const startLocationId = localStorage.getItem(startLocation);
            const endLocationId = localStorage.getItem(endLocation);

            if (!startLocationId) {
                throw new Error("Start location not found in localStorage");
            }
            if (!endLocationId) {
                throw new Error("End location not found in localStorage");
            }
            if(new Date(formData.startDate) < new Date() ||new Date(formData.endDate) < new Date()  ){
                throw new Error('Start/End Datum müssen in der Zukunft liegen');
            }

            // Build query parameters
            const params = new URLSearchParams();
            params.append("startLocation", startLocationId);
            params.append("endLocation", endLocationId);
            if (zwischenstopps) {
                params.append("lsb", zwischenstopps);
            }
            params.append("vehicleId", vehicleId);

            // Send POST request
            const response = await axios.post(
                `https://localhost:8443/private/Offer/create?${params.toString()}`,
                formData,
            {
                headers: {
                    Authorization: `Bearer ${token}`,
                }}
            );

            setSuccess("Offer created successfully!");
            console.log("Response:", response.data);

            navigate("/myOfferRequest");
        } catch (error: any) {
            setError(error.message || "An error occurred while creating the offer.");
        }
    };

    const handleCancel = () => {
        setStartLocation("");
        setEndLocation("");
        setZwischenstopps("");
        setVehicleId("");
        setFormData({
            negotiable: false,
            pricePeople: 0,
            priceCargoPerVolume: 0,
            restrictions: "",
            remainingCapacityPeople: 0,
            remainingCapacityWeight: 0,
            remainingVolume: 0,
            startDate: '',
            endDate: '',
        });
        setError(null);
        setSuccess(null);
        navigate("/dashboard");
    };

    const handleLocationCreatedSignal= (startId:any,endId:any,zwischenstoppIdArray:any) => {
        setLocationsCreated(!locationsCreated);
        setStartLocation(startId);
        setEndLocation(endId)
        setZwischenstopps(zwischenstoppIdArray.slice(1).join(', '))
    };

    useEffect(() => {
        const fetchAndCheckVehicles = async () => {
            const token = localStorage.getItem("token");
            if (!token) {
                setError("Kein Token gefunden. Bitte einloggen.");
                return;
            }

            try {
                const response = await axios.get("https://localhost:8443/private/vehicle", {
                    headers: { Authorization: `Bearer ${token}` },
                });
                setVehicles(response.data);
                setVehiclesChecked(true); // Markiere, dass Fahrzeuge geprüft wurden

                if (response.data.length === 0) {
                    setNoVehicles(true); // Keine Fahrzeuge vorhanden
                } else {
                    setNoVehicles(false);
                }
            } catch (err) {
                setError("Fehler beim Laden der Fahrzeugdaten.");
                console.error(err);
            }
        };

        fetchAndCheckVehicles();
    }, []);

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Neues Angebot erstellen</h2>
                </div>
                {!vehiclesChecked ? (
                        <div className="card-body text-center">
                            <p className="text-primary">🚗 Lade Fahrzeugdaten...</p>
                        </div>
                    ) :


                    noVehicles ? (
                            <div className="card-body text-center">
                                <p className="text-danger">⚠️ Keine Fahrzeuge gefunden! Bitte erstelle ein Fahrzeug, bevor du ein Angebot erstellen kannst.</p>
                                <button className="btn btn-primary" onClick={() => window.location.href = "/profile"}>
                                    ➕ Fahrzeug erstellen
                                </button>
                            </div>
                        ) :

                        !locationsCreated ? (
                                <CreateLocation onSendSignal={handleLocationCreatedSignal} type={0}/>
                            ) :

                            !vehicleSelected ? (
                                <div className="card-body">
                                    <h3 className="text-center">Wähle ein Fahrzeug</h3>
                                    {error && <p className="text-danger">{error}</p>}
                                    <div className="row">
                                        {vehicles.map((vehicle) => (
                                            <div key={vehicle.ID} className="col-md-4">
                                                <div className="card mb-3 p-3" style={{ cursor: "pointer" }} onClick={() => {
                                                    setVehicleId(vehicle.ID);
                                                    setVehicleSelected(true);
                                                }}>
                                                    <h5>{vehicle.brand} {vehicle.model}</h5>
                                                    <p><strong>ID:</strong> {vehicle.ID}</p>
                                                    <p><strong>Gewicht:</strong> {vehicle.vehicleWeight} kg</p>
                                                    <p><strong>Fläche:</strong> {vehicle.area} m²</p>
                                                    <p><strong>Max. Zuladung:</strong> {vehicle.maxCargoWeight} kg</p>
                                                    <p><strong>Kühlung:</strong> {vehicle.cooling ? "Ja" : "Nein"}</p>
                                                </div>
                                            </div>
                                        ))}
                                    </div>
                                </div>
                            ) : (
                        <div className="card-body">
                            <form onSubmit={(e) => {
                                e.preventDefault();
                                handleCreateOffer();
                    }}>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="negotiable">
                                Verhandelbar:
                                <input
                                    type="checkbox"
                                    className="form-check-input ms-2"
                                    id="negotiable"
                                    checked={formData.negotiable}
                                    onChange={(e) => setFormData({...formData, negotiable: e.target.checked})}
                                />
                            </label>
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="pricePeople">Preis pro Person:</label>
                            <input
                                type="number"
                                className="form-control"
                                name="pricePeople"
                                value={formData.pricePeople}
                                min = "0"
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="priceCargoPerVolume">Preis pro Frachtvolumen:</label>
                            <input
                                type="number"
                                className="form-control"
                                name="priceCargoPerVolume"
                                min = "0"
                                value={formData.priceCargoPerVolume}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="restrictions">Einschränkungen:</label>
                            <input
                                type="text"
                                className="form-control"
                                name="restrictions"
                                value={formData.restrictions}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="remainingCapacityPeople">Verbleibende Kapazität (Personen):</label>
                            <input
                                type="number"
                                className="form-control"
                                name="remainingCapacityPeople"
                                min = "0"
                                value={formData.remainingCapacityPeople}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="remainingCapacityWeight">Verbleibende Kapazität (Gewicht):</label>
                            <input
                                type="number"
                                className="form-control"
                                name="remainingCapacityWeight"
                                min = "0"
                                value={formData.remainingCapacityWeight}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="remainingVolume">Verbleibendes Volumen:</label>
                            <input
                                type="number"
                                className="form-control"
                                name="remainingVolume"
                                min = "0"
                                value={formData.remainingVolume}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="startDate">Startdatum:</label>
                            <input
                                type="date"
                                className="form-control"
                                name="startDate"
                                value={formData.startDate}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="endDate">Enddatum:</label>
                            <input
                                type="date"
                                className="form-control"
                                name="endDate"
                                value={formData.endDate}
                                onChange={handleInputChange}
                            />
                        </div>

                        <button type="submit" className="btn btn-primary">Angebot erstellen</button>
                        <button type="button" className="btn btn-secondary ms-2" onClick={handleCancel}>Abbrechen</button>
                    </form>
                    {error && <p className="mt-3 text-danger">{error}</p>}
                    {success && <p className="mt-3 text-success">{success}</p>}
                </div>)}
            </div>
        </div>
    );
};

export default CreateOffer;