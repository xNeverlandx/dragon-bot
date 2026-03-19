import { createSlice, type PayloadAction } from '@reduxjs/toolkit';
import type { LogEntry, LogLevel } from '../types/types';

let _id = 0;

interface LogState {
    entries: LogEntry[];
}

const initialState: LogState = {
    entries: [],
};

const logSlice = createSlice({
    name: 'log',
    initialState,
    reducers: {
        addLogEntry(state, action: PayloadAction<{ level: LogLevel; message: string }>) {
            state.entries.push({
                id: ++_id,
                level: action.payload.level,
                message: action.payload.message,
                timestamp: new Date().toISOString(),
            });
        },
        clearLog(state) {
            state.entries = [];
        },
    },
});

export const { addLogEntry, clearLog } = logSlice.actions;
export default logSlice.reducer;

