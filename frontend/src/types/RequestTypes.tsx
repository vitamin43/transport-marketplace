export interface User {
    ID: number;
    email: string;
    firstName: string;
    lastName: string;
}

export interface Location {
    country: string;
    staate: string;
    adress: string;
    plz: string;
    id: number;
}

export interface Request {
    ID: number;
    user: User;
    negotiable: boolean;
    pricePeople: number;
    priceCargoPerVolume: number;
    restrictions: string;
    distance: number;
    requestedCapacityWeight: number;
    requestedCapacityPeople: number;
    requestedVolume: number;
    accepted: boolean | null;
    startLocation: Location;
    endLocation: Location;
    locationInbetween: Location[];
    startDate: string | null;
    endDate: string | null;
    current: string;
    startweight: number;
}