export interface GameStatus {
    gameId: string;
    score: number;
    gold: number;
    lives: number;
    turn: number;
    lastMission: string;
    running: boolean;
    lastAction: string;
    lastActionDetail: string;
}

export type LogLevel = "info" | "success" | "warning" | "error";

export interface LogEntry {
    id: number;
    level: LogLevel;
    message: string;
    timestamp: string;
}
