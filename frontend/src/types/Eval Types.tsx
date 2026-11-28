export interface EvalPassanger {
    ID: number,
    stars: number,
    onTime: boolean,
    keptAgreement: boolean,
    wouldDriveAgain: boolean,
    comments: string,
    cargoDestroyed: boolean,
    fromuser:number,
    touser:number
}

export interface EvalDriver {
    ID: number,
    stars: number,
    onTime: boolean,
    keptAgreement: boolean,
    wouldDriveAgain: boolean,
    comments: string,
    fromuser:number,
    touser:number
}