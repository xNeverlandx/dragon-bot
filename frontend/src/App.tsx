import { useEffect, useCallback } from "react";
import { useAppDispatch, useAppSelector } from "./store/hooks";
import { startGameThunk, stopGameThunk, dismissError, statusReceived, sseConnected, sseDisconnected } from "./store/gameSlice";
import { subscribeToStatus } from "./api/backendApi";
import GamePanel from "./components/GamePanel";
import LogPanel from "./components/LogPanel";
import styles from "./App.module.css";

export default function App() {
    const dispatch = useAppDispatch();
    const { actionLoading, error } = useAppSelector(s => s.game);

    useEffect(() => {
        const es = subscribeToStatus(
            (s) => {
                dispatch(statusReceived(s));
            },
            () => {
                dispatch(sseDisconnected());
            },
        );
        es.onopen = () => dispatch(sseConnected());
        return () => es.close();
    }, [dispatch]);
    const handleStart = useCallback(() => dispatch(startGameThunk()), [dispatch]);
    const handleStop = useCallback(() => dispatch(stopGameThunk()), [dispatch]);
    const handleDismissError = useCallback(() => dispatch(dismissError()), [dispatch]);
    return (
        <div className={styles.app}>
            <header className={styles.topBar}>
                <div className={styles.brand}>
                    <span>Dragon Bot</span>
                </div>
            </header>
            {error && (
                <div className={styles.errorBanner} role="alert">
                    <span>Warning: {error}</span>
                    <button className={styles.errorDismiss} onClick={handleDismissError} aria-label="Dismiss error">x</button>
                </div>
            )}
            <main className={styles.dashboard}>
                <GamePanel onStart={handleStart} onStop={handleStop} loading={actionLoading} />
                <LogPanel />
            </main>
        </div>
    );
}