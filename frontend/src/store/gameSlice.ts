import { createSlice, createAsyncThunk, type PayloadAction } from '@reduxjs/toolkit';
import { startGame, stopGame } from '../api/backendApi';
import { addLogEntry, clearLog } from './logSlice';
import type { GameStatus } from '../types/types';
import type { RootState } from './index';
import type { Middleware } from '@reduxjs/toolkit';

export const DEFAULT_STATUS: GameStatus = {
    gameId: '',
    score: 0,
    gold: 0,
    lives: 0,
    turn: 0,
    lastMission: '',
    running: false,
    lastAction: '',
    lastActionDetail: '',
};

interface GameState {
    status: GameStatus;
    actionLoading: boolean;
    error: string | null;
}

const initialState: GameState = {
    status: DEFAULT_STATUS,
    actionLoading: false,
    error: null,
};

export const startGameThunk = createAsyncThunk<void, void, { state: RootState }>(
    'game/start',
    async (_, { dispatch }) => {
        const msg = await startGame();
        dispatch(clearLog());
        dispatch(addLogEntry({ level: 'success', message: `Game started. ${msg ?? ''}`.trim() }));
    },
);

export const stopGameThunk = createAsyncThunk<void, void, { state: RootState }>(
    'game/stop',
    async (_, { dispatch, getState }) => {
        const score = getState().game.status.score;
        const msg = await stopGame();
        dispatch(addLogEntry({
            level: 'warning',
            message: `Game stopped. Score: ${score}. ${msg ?? ''}`.trim(),
        }));
    },
);

const gameSlice = createSlice({
    name: 'game',
    initialState,
    reducers: {
        dismissError(state) {
            state.error = null;
        },
        sseConnected(state) {
            state.error = null;
        },
        sseDisconnected(state) {
            state.error = 'SSE connection lost – reconnecting';
        },
        statusReceived(state, action: PayloadAction<GameStatus>) {
            state.status = action.payload;
            state.error = null;
        },
    },
    extraReducers: builder => {
        builder
            .addCase(startGameThunk.pending, state => {
                state.actionLoading = true;
                state.error = null;
            })
            .addCase(startGameThunk.fulfilled, state => {
                state.actionLoading = false;
            })
            .addCase(startGameThunk.rejected, (state, action) => {
                state.actionLoading = false;
                state.error = action.error.message ?? 'Failed to start game';
            });

        builder
            .addCase(stopGameThunk.pending, state => {
                state.actionLoading = true;
                state.error = null;
            })
            .addCase(stopGameThunk.fulfilled, state => {
                state.actionLoading = false;
            })
            .addCase(stopGameThunk.rejected, (state, action) => {
                state.actionLoading = false;
                state.error = action.error.message ?? 'Failed to stop game';
            });
    },
});

export const { dismissError, sseConnected, sseDisconnected, statusReceived } = gameSlice.actions;
export default gameSlice.reducer;

export const sseLogMiddleware: Middleware<object, RootState> = (storeApi) => (next) => (action) => {
    if (statusReceived.match(action)) {
        const prev = storeApi.getState().game.status;
        const s = action.payload as GameStatus;

        const result = next(action);

        if (s.running && s.turn !== prev.turn && s.turn > 0) {
            storeApi.dispatch(addLogEntry({
                level: 'info',
                message: `Turn ${s.turn} — Score: ${s.score} | Gold: ${s.gold} | Lives: ${s.lives}`,
            }));
        }

        if (s.lastAction && s.lastActionDetail &&
            (s.lastAction !== prev.lastAction || s.lastActionDetail !== prev.lastActionDetail)) {

            const levelMap: Record<string, 'success' | 'error' | 'warning' | 'info'> = {
                mission_success: 'success',
                mission_fail: 'error',
                purchase_success: 'info',
                purchase_fail: 'warning',
                skip: 'warning',
            };
            const level = levelMap[s.lastAction] ?? 'info';

            storeApi.dispatch(addLogEntry({ level, message: s.lastActionDetail }));
        }

        if (prev.running && !s.running && prev.gameId === s.gameId && prev.gameId !== '') {
            storeApi.dispatch(addLogEntry({
                level: 'warning',
                message: `Game over! Final score: ${s.score}`,
            }));
        }

        return result;
    }
    return next(action);
};
