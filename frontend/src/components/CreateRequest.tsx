import React, { useState } from "react";
import axios from "axios";
import CreateLocation from "../components/Location.tsx";
import { useNavigate } from "react-router-dom";

const CreateRequest: React.FC = () => {
    const [startLocation, setStartLocation] = useState<string>("");
    const [endLocation, setEndLocation] = useState<string>("");
    const [zwischenstopps, setZwischenstopps] = useState<string>(""); // Optional
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        negotiable: false,
        pricePeople: 0,
        priceCargoPerVolume: 0,
        restrictions: "",
        requestedCapacityPeople: 0,
        requestedCapacityWeight: 0,
        requestedVolume: 0,
        startDate: '',
        endDate: '',
    });
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);
    const token = localStorage.getItem("token");
    const [locationsCreated, setLocationsCreated ] = useState(false);


    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormData((prevData) => ({
            ...prevData,
            [name]: name === "negotiable" ? value === "true" : value, // Handle boolean for negotiable
        }));
    };

    const handleCreateRequest = async () => {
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

            // Send POST request
            const response = await axios.post(
                `https://localhost:8443/private/Request/create?${params.toString()}`,
                formData,{
                headers: {
                    Authorization: `Bearer ${token}`,
                }}
            );

            setSuccess("Request created successfully!");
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
        setFormData({
            negotiable: false,
            pricePeople: 0,
            priceCargoPerVolume: 0,
            restrictions: "",
            requestedCapacityPeople: 0,
            requestedCapacityWeight: 0,
            requestedVolume: 0,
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

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Neue Anfrage erstellen</h2>
                </div>
                {!locationsCreated ? <CreateLocation onSendSignal={handleLocationCreatedSignal} type={0}/> :
                <div className="card-body">
                    <form onSubmit={(e) => {
                        e.preventDefault();
                        handleCreateRequest();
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
                                min = "0"
                                value={formData.pricePeople}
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
                            <label className="form-label" htmlFor="requestedCapacityPeople">Angefragte Kapazität
                                (Personen):</label>
                            <input
                                type="number"
                                className="form-control"
                                name="requestedCapacityPeople"
                                min = "0"
                                value={formData.requestedCapacityPeople}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="requestedCapacityWeight">Angefragte Kapazität
                                (Gewicht):</label>
                            <input
                                type="number"
                                className="form-control"
                                name="requestedCapacityWeight"
                                min = "0"
                                value={formData.requestedCapacityWeight}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="requestedVolume">Angefragte Volumen:</label>
                            <input
                                type="number"
                                className="form-control"
                                name="requestedVolume"
                                min = "0"
                                value={formData.requestedVolume}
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

                        <button type="submit" className="btn btn-primary">Anfrage erstellen</button>
                        <button type="button" className="btn btn-secondary ms-2" onClick={handleCancel}>Abbrechen</button>

                        {error && <p className="mt-3 text-danger">{error}</p>}
                        {success && <p className="mt-3 text-success">{success}</p>}
                    </form>
                </div>
}
            </div>
        </div>
    );
};

export default CreateRequest;
