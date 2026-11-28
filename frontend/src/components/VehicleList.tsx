import axios from "axios";
import "bootstrap/dist/css/bootstrap.min.css";
import {useState} from "react";

interface Vehicle {
    ID: number;
    brand: string;
    model: string;
    vehicleWeight: number;
    area: number;
    maxCargoWeight: number;
    cooling: boolean;
    maxNumberOfPeople: number;
    other: string;
}

const VehicleList: React.FC<{ vehicles: Vehicle[]; refetch?: () => void }> = ({ vehicles, refetch }) => {
    const [error, setError] = useState<string | null>(null);
    const [editingVehicle, setEditingVehicle] = useState<Vehicle | null>(null);
    const [errors, setErrors] = useState<Record<string, string>>({});


    const deleteVehicle = (vehicle: Vehicle) => {
        const token = localStorage.getItem("token");
        if (!token) return;

        axios
            .delete("https://localhost:8443/private/vehicle", {
                headers: { Authorization: `Bearer ${token}` },
                data: vehicle,
            })
            .then(() => {
                if (refetch) refetch();
            })
            .catch((err) => {
                setError("Fehler beim Löschen des Fahrzeugs. Fahrzeuge können nicht gelöscht werden, wenn sie schon in einem Angebot enthalten sind");
                console.error("Fehler beim Bearbeiten des Fahrzeugs.  Fahrzeuge können nicht gelöscht werden, wenn sie schon in einem Angebot enthalten sind.", err);
            });
    };

    const handleEditChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        if (!editingVehicle) return;

        const { name, value, type } = e.target;
        let fieldValue: string | number | boolean = value;

        if (type === "checkbox" && e.target instanceof HTMLInputElement) {
            fieldValue = e.target.checked;
        }

        setEditingVehicle({ ...editingVehicle, [name]: fieldValue });
    };


    const saveEdit = () => {
        if (!editingVehicle) return;
        const token = localStorage.getItem("token");
        if (!token) return;

        axios
            .put("https://localhost:8443/private/vehicle", editingVehicle, {
                headers: { Authorization: `Bearer ${token}`, "Content-Type": "application/json" },
            })
            .then(() => {
                if (refetch) refetch();
                setEditingVehicle(null);
                setErrors({});
            })
            .catch((err) => {
                if (err.response?.data?.errors) {
                    setErrors(err.response.data.errors); // 🔹 Spezifische Fehler vom Backend setzen
                } else {
                    setErrors({ global: "Fehler beim Bearbeiten des Fahrzeugs." });
                }
                console.error("Fehler beim Bearbeiten des Fahrzeugs", err);
            });
    };

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Fahrzeugliste</h2>
                </div>
                <div className="card-body">
                    {error && <p style={{ color: "red" }}>{error}</p>}
                    <ul className="list-unstyled">
                        {vehicles.map((vehicle) => (
                            <li key={vehicle.ID} className="mb-3">
                                {editingVehicle?.ID === vehicle.ID ? (
                                    <form onSubmit={(e) => {
                                        e.preventDefault();
                                        saveEdit();
                                    }}>
                                        <div className="mb-3">
                                            <label className="form-label">Marke:</label>
                                            <input
                                                type="text"
                                                name="brand"
                                                className="form-control"
                                                value={editingVehicle.brand}
                                                onChange={handleEditChange}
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
                                                value={editingVehicle.model}
                                                onChange={handleEditChange}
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
                                                value={editingVehicle.vehicleWeight}
                                                step = "0.1"
                                                min = "0.0"
                                                onChange={handleEditChange}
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
                                                value={editingVehicle.area}
                                                step = "0.1"
                                                min = "0.0"
                                                onChange={handleEditChange}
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
                                                value={editingVehicle.maxCargoWeight}
                                                step = "0.1"
                                                min = "0.0"
                                                onChange={handleEditChange}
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
                                                checked={editingVehicle.cooling}
                                                onChange={handleEditChange}
                                            />
                                            {errors.cooling && <p className="text-danger">{errors.cooling}</p>}
                                        </div>
                                        <div className="mb-3">
                                            <label className="form-label">Max. Anzahl Personen:</label>
                                            <input
                                                type="number"
                                                name="maxNumberOfPeople"
                                                className="form-control"
                                                value={editingVehicle.maxNumberOfPeople}
                                                step = "1"
                                                min = "0"
                                                onChange={handleEditChange}
                                                required
                                            />
                                            {errors.maxNumberOfPeople && <p className="text-danger">{errors.maxNumberOfPeople}</p>}
                                        </div>
                                        <div className="mb-3">
                                            <label className="form-label">Sonstiges:</label>
                                            <textarea
                                                name="other"
                                                className="form-control"
                                                value={editingVehicle.other}
                                                onChange={handleEditChange}
                                                style={{ height: "100px" }}
                                            />
                                            {errors.other && <p className="text-danger">{errors.other}</p>}
                                        </div>
                                        <button type="submit" className="btn btn-primary me-2">Speichern</button>
                                        <button type="button" className="btn btn-secondary me-2" onClick={() => setEditingVehicle(null)}>Abbrechen</button>
                                    </form>
                                ) : (
                                    <div style={{ marginLeft: '20px' }}>
                                        <div style={{ display: 'flex', flexDirection: 'column' }}>
                                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                                <strong style={{ width: '200px' }}>ID:</strong>
                                                <span style={{ marginLeft: '10px' }}>{vehicle.ID}</span>
                                            </div>
                                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                                <strong style={{ width: '200px' }}>Marke:</strong>
                                                <span style={{ marginLeft: '10px' }}>{vehicle.brand}</span>
                                            </div>
                                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                                <strong style={{ width: '200px' }}>Modell:</strong>
                                                <span style={{ marginLeft: '10px' }}>{vehicle.model}</span>
                                            </div>
                                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                                <strong style={{ width: '200px' }}>Gewicht:</strong>
                                                <span style={{ marginLeft: '10px' }}>{vehicle.vehicleWeight} kg</span>
                                            </div>
                                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                                <strong style={{ width: '200px' }}>Fläche:</strong>
                                                <span style={{ marginLeft: '10px' }}>{vehicle.area} m²</span>
                                            </div>
                                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                                <strong style={{ width: '200px' }}>Maximale Zuladung:</strong>
                                                <span style={{ marginLeft: '10px' }}>{vehicle.maxCargoWeight} kg</span>
                                            </div>
                                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                                <strong style={{ width: '200px' }}>Kühlung:</strong>
                                                <span style={{ marginLeft: '10px' }}>{vehicle.cooling ? "Ja" : "Nein"}</span>
                                            </div>
                                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                                <strong style={{ width: '200px' }}>Max. Personenanzahl:</strong>
                                                <span style={{ marginLeft: '10px' }}>{vehicle.maxNumberOfPeople}</span>
                                            </div>
                                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                                <strong style={{ width: '200px' }}>Sonstiges:</strong>
                                                <span style={{ marginLeft: '10px' }}>{vehicle.other}</span>
                                            </div>
                                        </div>
                                        <button className="btn btn-primary mt-2" onClick={() => setEditingVehicle(vehicle)}>Bearbeiten</button>
                                        <button className="btn btn-danger ms-2 mt-2" onClick={() => deleteVehicle(vehicle)}>Löschen</button>
                                    </div>
                                )}
                                <hr />
                            </li>
                        ))}
                    </ul>
                </div>
            </div>
        </div>
    );
};

export default VehicleList;
