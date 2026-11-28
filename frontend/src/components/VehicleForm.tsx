import React, { useState } from 'react';
import axios from 'axios';

interface VehicleFormProps {
    onClose: () => void;
    onVehicleAdded?: () => void;
}

const VehicleForm: React.FC<VehicleFormProps> = ({ onClose, onVehicleAdded }) => {
    const [formData, setFormData] = useState({
        brand: '',
        model: '',
        vehicleWeight: 0,
        area: 0,
        maxCargoWeight: 0,
        cooling: false,
        maxNumberOfPeople: 0,
        other: '',
    });

    const [error] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);
    const [errors, setErrors] = useState<Record<string, string>>({});


    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        const { name, value, type } = e.target;
        let fieldValue: string | number | boolean = value;

        if (type === "checkbox" && e.target instanceof HTMLInputElement) {
            fieldValue = e.target.checked;
        } else if (type === "number") {
            fieldValue = parseFloat(value) || 0;
        }

        setFormData((prev) => ({
            ...prev,
            [name]: fieldValue,
        }));
    };


    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();

        const token = localStorage.getItem("token");
        if (!token) {
            setErrors({ global: "Kein Token gefunden. Bitte melde dich an." });
            return;
        }

        try {
            await axios.post("https://localhost:8443/private/vehicle", formData, {
                headers: {
                    Authorization: `Bearer ${token}`,
                    "Content-Type": "application/json",
                },
            });

            setSuccess("Fahrzeug erfolgreich hinzugefügt!");
            setErrors({});

            if (onVehicleAdded) {
                onVehicleAdded();
            }

            setTimeout(() => {
                onClose();
            }, 1000);

            window.location.reload();
        } catch (err: any) {
            if (err.response?.data?.errors) {
                setErrors(err.response.data.errors); // Setze spezifische Fehler vom Backend
            } else {
                setErrors({ global: err.response?.data?.message || "Fehler beim Hinzufügen des Fahrzeugs." });
            }
            setSuccess(null);
        }
    };

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Fahrzeug hinzufügen</h2>
                </div>
                <div className="card-body">
                    {error && <p style={{ color: 'red' }}>{error}</p>}
                    {success && <p style={{ color: 'green' }}>{success}</p>}
                    <form onSubmit={handleSubmit}>
                        <div className="mb-3">
                            <label className="form-label">Marke:</label>
                            <input
                                type="text"
                                name="brand"
                                className="form-control"
                                value={formData.brand}
                                onChange={handleChange}
                                required
                            />
                            {errors.brand && <p className="text-danger">{errors.brand}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Modell:</label>
                            <input
                                type="text"
                                name="model"
                                className="form-control"
                                value={formData.model}
                                onChange={handleChange}
                                required
                            />
                            {errors.model && <p className="text-danger">{errors.model}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Fahrzeuggewicht (kg):</label>
                            <input
                                type="number"
                                name="vehicleWeight"
                                className="form-control"
                                value={formData.vehicleWeight}
                                onChange={handleChange}
                                step="0.1"
                                min="0.0"
                                required
                            />
                            {errors.vehicleWeight && <p className="text-danger">{errors.vehicleWeight}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Fläche (m²):</label>
                            <input
                                type="number"
                                name="area"
                                className="form-control"
                                value={formData.area}
                                onChange={handleChange}
                                step="0.1"
                                min="0.0"
                                required
                            />
                            {errors.area && <p className="text-danger">{errors.area}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Max. Frachtgewicht (kg):</label>
                            <input
                                type="number"
                                name="maxCargoWeight"
                                className="form-control"
                                value={formData.maxCargoWeight}
                                onChange={handleChange}
                                step="0.1"
                                min="0.0"
                                required
                            />
                            {errors.maxCargoWeight && <p className="text-danger">{errors.maxCargoWeight}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Kühlung:</label>
                            <input
                                type="checkbox"
                                className="form-check-input ms-2"
                                name="cooling"
                                checked={formData.cooling}
                                onChange={handleChange}
                            />
                            {errors.cooling && <p className="text-danger">{errors.cooling}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Max. Anzahl Personen:</label>
                            <input
                                type="number"
                                name="maxNumberOfPeople"
                                className="form-control"
                                value={formData.maxNumberOfPeople}
                                step="1"
                                min="0"
                                onChange={handleChange}
                                required
                            />
                            {errors.maxNumberOfPeople && <p className="text-danger">{errors.maxNumberOfPeople}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Sonstiges:</label>
                            <textarea
                                name="other"
                                className="form-control"
                                value={formData.other}
                                onChange={handleChange}
                                rows={3}
                            />
                            {errors.other && <p className="text-danger">{errors.other}</p>}
                        </div>
                        <button type="submit" className="btn btn-primary">Fahrzeug hinzufügen</button>
                        <button type="button" className="btn btn-secondary ms-2" onClick={onClose}>
                            Abbrechen
                        </button>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default VehicleForm;
