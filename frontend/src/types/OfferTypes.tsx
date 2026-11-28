export interface User {
    ID: number;
    email: string;
    firstName: string;
    lastName: string;
}

export interface Vehicle {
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

export interface Location {
    country: string;
    staate: string;
    adress: string;
    plz: string;
    id: number;
}

export interface Offer {
    ID: number;
    user: User;
    negotiable: boolean;
    pricePeople: number;
    priceCargoPerVolume: number;
    restrictions: string;
    distance: number;
    remainingCapacityWeight: number;
    remainingCapacityPeople: number;
    remainingVolume: number;
    assignedVehicle: Vehicle;
    startLocation: Location;
    endLocation: Location;
    locationInbetween: Location[];
    startDate: string | null;
    endDate: string | null;
    current: string;
    startweight: number;
    takerlist:User[];
}
