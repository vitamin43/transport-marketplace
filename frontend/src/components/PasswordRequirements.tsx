import React from "react";

interface PasswordRequirementsProps {
    password: string;
}

const PasswordRequirements: React.FC<PasswordRequirementsProps> = ({ password }) => {
    const passwordRequirements = {
        length: password.length >= 8 && password.length <= 100,
        uppercase: /[A-Z]/.test(password),
        lowercase: /[a-z]/.test(password),
        digit: /[0-9]/.test(password),
        specialChar: /[#$%^&+=!]/.test(password),
    };

    return (
        <ul className="list-unstyled small">
            <li style={{color: passwordRequirements.length ? "green" : "red"}}>{passwordRequirements.length ? "✅" : "❌"} 8-100
                Zeichen
            </li>
            <li style={{color: passwordRequirements.uppercase ? "green" : "red"}}>{passwordRequirements.uppercase ? "✅" : "❌"} Großbuchstabe</li>
            <li style={{color: passwordRequirements.lowercase ? "green" : "red"}}>{passwordRequirements.lowercase ? "✅" : "❌"} Kleinbuchstabe</li>
            <li style={{color: passwordRequirements.digit ? "green" : "red"}}>{passwordRequirements.digit ? "✅" : "❌"} Zahl</li>
            <li style={{color: passwordRequirements.specialChar ? "green" : "red"}}>{passwordRequirements.specialChar ? "✅" : "❌"} Sonderzeichen
                (#$%^&+=!)
            </li>
        </ul>
    );
};

export default PasswordRequirements;
