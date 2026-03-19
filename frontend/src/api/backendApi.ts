import axios, {AxiosError} from 'axios';
import type {GameStatus} from '../types/types';

export class ApiError extends Error {
    statusCode: number | undefined;

    constructor(statusCode: number | undefined, message: string) {
        super(message);
        this.name = 'ApiError';
        this.statusCode = statusCode;
    }
}

function extractError(e: unknown): never {
    if (e instanceof AxiosError) {
        const data = e.response?.data;
        const serverMsg =
            typeof data === 'string'
                ? data
                : data?.message ?? data?.error ?? null;
        const msg = serverMsg ?? e.message ?? 'Unknown network error';
        throw new ApiError(e.response?.status, String(msg));
    }
    throw new ApiError(undefined, e instanceof Error ? e.message : String(e));
}

const api = axios.create({
    baseURL: '/game',
    timeout: 15_000,
    headers: {'Content-Type': 'application/json', Accept: 'application/json'},
});

export async function startGame(): Promise<string> {
    try {
        const r = await api.post<string>('/start');
        return r.data ?? '';
    } catch (e) {
        extractError(e);
    }
}

export async function stopGame(): Promise<string> {
    try {
        const r = await api.post<string>('/stop');
        return r.data ?? '';
    } catch (e) {
        extractError(e);
    }
}

export function subscribeToStatus(
    onStatus: (s: GameStatus) => void,
    onError?: (e: Event) => void,
): EventSource {
    const es = new EventSource('/game/status/stream');

    es.addEventListener('status', (e: MessageEvent) => {
        try {
            const raw = JSON.parse(e.data);
            const s: GameStatus = {
                gameId: String(raw.gameId ?? ''),
                score: Number(raw.score ?? 0),
                gold: Number(raw.gold ?? 0),
                lives: Number(raw.lives ?? 0),
                turn: Number(raw.turn ?? 0),
                lastMission: String(raw.lastMission ?? ''),
                running: Boolean(raw.running),
                lastAction: String(raw.lastAction ?? ''),
                lastActionDetail: String(raw.lastActionDetail ?? ''),
            };
            onStatus(s);
        } catch {
        }
    });

    if (onError) {
        es.onerror = onError;
    }

    return es;
}

