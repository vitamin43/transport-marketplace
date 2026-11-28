import React from "react";
import CreateRequest from "../components/CreateRequest.tsx";

const CreateRequestPage: React.FC = () => {
    return (
        <div className="container mt-4">
            <div className="card shadow-lg">
                <div className="card-body">
                    <CreateRequest />
                </div>
            </div>
        </div>
    );
};

export default CreateRequestPage;