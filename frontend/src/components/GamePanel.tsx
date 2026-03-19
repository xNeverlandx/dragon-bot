import { useAppSelector } from "../store/hooks";
import styles from "./GamePanel.module.css";
interface GamePanelProps {
    onStart: () => void;
    onStop: () => void;
    loading: boolean;
}
export default function GamePanel({ onStart, onStop, loading }: GamePanelProps) {
    const status = useAppSelector(s => s.game.status);
    const isRunning = status.running;
    return (
        <section className={styles.panel} aria-label="Game control panel">
            <div className={styles.header}>
                <h1 className={styles.title}>Dragons of Mugloar</h1>
                <p className={styles.subtitle}>Automated Dragon Adventure Bot</p>
            </div>
            <div
                className={`${styles.statusBadge} ${isRunning ? styles.running : styles.stopped}`}
                role="status"
                aria-live="polite"
            >
                <span className={styles.statusDot} aria-hidden="true" />
                {isRunning ? "Battle in progress..." : "Game stopped"}
            </div>
            {status.gameId && (
                <p className={styles.gameId}>
                    <span className={styles.gameIdLabel}>Game ID</span>
                    <span className={styles.gameIdValue}>{status.gameId}</span>
                </p>
            )}
            <div className={styles.statsGrid} role="list" aria-label="Game statistics">
                <StatCard label="Score" value={status.score} highlight />
                <StatCard label="Gold" value={status.gold} />
                <StatCard label="Lives" value={status.lives} />
                <StatCard label="Turn" value={status.turn} />
            </div>
            {status.lastMission && (
                <div className={styles.missionBanner} aria-label="Last mission">
                    <p className={styles.missionLabel}>Last mission</p>
                    <p className={styles.missionText}>{status.lastMission}</p>
                </div>
            )}
            <div className={styles.controls}>
                <button
                    className={styles.btnStart}
                    onClick={onStart}
                    disabled={isRunning || loading}
                    aria-busy={loading && !isRunning}
                >
                    {loading && !isRunning ? "Starting..." : "Start Game"}
                </button>
                <button
                    className={styles.btnStop}
                    onClick={onStop}
                    disabled={!isRunning || loading}
                    aria-busy={loading && isRunning}
                >
                    {loading && isRunning ? "Stopping..." : "Stop Game"}
                </button>
            </div>
        </section>
    );
}
interface StatCardProps {
    label: string;
    value: number;
    highlight?: boolean;
}
function StatCard({ label, value, highlight }: StatCardProps) {
    return (
        <div className={`${styles.statCard} ${highlight ? styles.highlight : ""}`} role="listitem">
            <span className={styles.statValue}>{value.toLocaleString()}</span>
            <span className={styles.statLabel}>{label}</span>
        </div>
    );
}