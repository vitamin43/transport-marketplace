import React from "react";

interface ProfileFormProps {
    userData: any;
    errors: Record<string, string>;
    editing: boolean;
    setEditing: (value: boolean) => void;
    handleInputChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
    handleSave: () => void;
    handleCancel: () => void;
}

const ProfileForm: React.FC<ProfileFormProps> = ({
                                                     userData,
                                                     errors,
                                                     editing,
                                                     setEditing,
                                                     handleInputChange,
                                                     handleSave,
                                                     handleCancel,
                                                 }) => {
    return (
        <>
            {editing ? (
                <>
                    <form
                        onSubmit={(e) => {
                            e.preventDefault();
                            handleSave();
                        }}
                    >
                        <div className="mb-3">
                            <label className="form-label">Vorname:</label>
                            <input
                                type="text"
                                className="form-control"
                                name="firstName"
                                value={userData.firstName}
                                onChange={handleInputChange}
                                required
                            />
                            {errors.firstName && <p className="text-danger">{errors.firstName}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Nachname:</label>
                            <input
                                type="text"
                                className="form-control"
                                name="lastName"
                                value={userData.lastName}
                                onChange={handleInputChange}
                                required
                            />
                            {errors.lastName && <p className="text-danger">{errors.lastName}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">E-Mail:</label>
                            <input
                                type="email"
                                className="form-control"
                                name="email"
                                value={userData.email}
                                disabled
                            />
                            <small className="text-muted">
                                E-Mail kann nicht geändert werden.
                            </small>
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Geburtstag:</label>
                            <input
                                type="date"
                                className="form-control"
                                name="birthday"
                                value={userData.birthday}
                                onChange={handleInputChange}
                                required
                            />
                            {errors.birthday && <p className="text-danger">{errors.birthday}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Telefonnummer:</label>
                            <input
                                type="tel"
                                className="form-control"
                                name="phone_number"
                                value={userData.phone_number}
                                onChange={handleInputChange}
                                required
                            />
                            {errors.phone_number && <p className="text-danger">{errors.phone_number}</p>}
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Notiz:</label>
                            <input
                                type="text"
                                className="form-control"
                                name="note"
                                value={userData.note}
                                onChange={handleInputChange}
                            />
                            {errors.note && <p className="text-danger">{errors.note}</p>}
                        </div>
                        <button type="submit" className="btn btn-primary me-2">
                            Speichern
                        </button>
                        <button
                            type="button"
                            className="btn btn-secondary"
                            onClick={handleCancel}
                        >
                            Abbrechen
                        </button>
                    </form>
                </>
            ) : (
                <div style={{ marginLeft: "20px" }}>
                    <div style={{ display: "flex", flexDirection: "column" }}>
                        <div style={{ display: "flex", marginBottom: "5px" }}>
                            <strong style={{ width: "200px" }}>Vorname:</strong>
                            <span style={{ marginLeft: "10px" }}>{userData.firstName}</span>
                        </div>
                        <div style={{ display: "flex", marginBottom: "5px" }}>
                            <strong style={{ width: "200px" }}>Nachname:</strong>
                            <span style={{ marginLeft: "10px" }}>{userData.lastName}</span>
                        </div>
                        <div style={{ display: "flex", marginBottom: "5px" }}>
                            <strong style={{ width: "200px" }}>E-Mail:</strong>
                            <span style={{ marginLeft: "10px" }}>{userData.email}</span>
                        </div>
                        <div style={{ display: "flex", marginBottom: "5px" }}>
                            <strong style={{ width: "200px" }}>Geburtstag:</strong>
                            <span style={{ marginLeft: "10px" }}>{userData.birthday}</span>
                        </div>
                        <div style={{ display: "flex", marginBottom: "5px" }}>
                            <strong style={{ width: "200px" }}>Telefonnummer:</strong>
                            <span style={{ marginLeft: "10px" }}>{userData.phone_number}</span>
                        </div>
                        <div style={{ display: "flex", marginBottom: "5px" }}>
                            <strong style={{ width: "200px" }}>Notiz:</strong>
                            <span style={{ marginLeft: "10px" }}>{userData.note}</span>
                        </div>
                    </div>
                    <button
                        className="btn btn-primary mt-2"
                        onClick={() => setEditing(true)}
                    >
                        Bearbeiten
                    </button>
                </div>
            )}
        </>
    );
};

export default ProfileForm;
