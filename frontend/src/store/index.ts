import { configureStore } from '@reduxjs/toolkit';
import gameReducer, { sseLogMiddleware } from './gameSlice';
import logReducer from './logSlice';

export const store = configureStore({
    reducer: {
        game: gameReducer,
        log: logReducer,
    },
    middleware: (getDefaultMiddleware) =>
        getDefaultMiddleware().concat(sseLogMiddleware),
});

export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;

