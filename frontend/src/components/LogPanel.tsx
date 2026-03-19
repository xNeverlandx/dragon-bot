import { useEffect, useRef, useState, useMemo } from "react";
import { useAppDispatch, useAppSelector } from "../store/hooks";
import { clearLog } from "../store/logSlice";
import type { LogLevel } from "../types/types";
import styles from "./LogPanel.module.css";

const ICONS: Record<LogLevel, string> = {
    info:    "[i]",
    success: "[ok]",
    warning: "[!]",
    error:   "[x]",
};

const PAGE_SIZE = 50;

function formatTime(iso: string): string {
    return new Date(iso).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit", second: "2-digit" });
}

export default function LogPanel() {
    const dispatch  = useAppDispatch();
    const entries   = useAppSelector(s => s.log.entries);
    const bottomRef = useRef<HTMLDivElement>(null);

    const totalPages = Math.max(1, Math.ceil(entries.length / PAGE_SIZE));

    const [pinnedPage, setPinnedPage] = useState<number | null>(null);

    const page = pinnedPage !== null && pinnedPage <= totalPages ? pinnedPage : totalPages;

    const handlePageChange = (p: number | ((prev: number) => number)) => {
        const next = typeof p === "function" ? p(page) : p;
        setPinnedPage(next >= totalPages ? null : next);
    };

    const prevEntryCount = useRef(entries.length);
    useEffect(() => {
        if (entries.length !== prevEntryCount.current && pinnedPage === null) {
            bottomRef.current?.scrollIntoView({ behavior: "smooth" });
        }
        prevEntryCount.current = entries.length;
    }, [entries.length, pinnedPage]);

    const pageEntries = useMemo(() => {
        const start = (page - 1) * PAGE_SIZE;
        return entries.slice(start, start + PAGE_SIZE);
    }, [entries, page]);

    const pageNumbers = useMemo(() => {
        if (totalPages <= 7) return Array.from({ length: totalPages }, (_, i) => i + 1);
        const pages: (number | "…")[] = [];
        const addPage = (p: number) => { if (!pages.includes(p)) pages.push(p); };
        addPage(1);
        if (page > 3) pages.push("…");
        for (let i = Math.max(2, page - 1); i <= Math.min(totalPages - 1, page + 1); i++) addPage(i);
        if (page < totalPages - 2) pages.push("…");
        addPage(totalPages);
        return pages;
    }, [page, totalPages]);

    return (
        <section className={styles.panel} aria-label="Activity log">
            <div className={styles.header}>
                <h2 className={styles.title}>
                    Activity Log
                    {entries.length > 0 && (
                        <span className={styles.entryCount}>{entries.length}</span>
                    )}
                </h2>
                {entries.length > 0 && (
                    <button className={styles.clearBtn} onClick={() => { dispatch(clearLog()); setPinnedPage(null); }} aria-label="Clear log">
                        Clear
                    </button>
                )}
            </div>

            <div className={styles.logList} role="log" aria-live="polite" aria-label="Game events">
                {entries.length === 0 ? (
                    <div className={styles.empty}>
                        <span className={styles.emptyIcon} aria-hidden="true">[ ]</span>
                        <span className={styles.emptyText}>No activity yet. Start a game!</span>
                    </div>
                ) : (
                    pageEntries.map(entry => (
                        <div key={entry.id} className={`${styles.logEntry} ${styles[entry.level]}`}>
                            <span className={styles.entryIcon} aria-hidden="true">{ICONS[entry.level]}</span>
                            <div className={styles.entryBody}>
                                <p className={styles.entryMessage}>{entry.message}</p>
                                <time className={styles.entryTime} dateTime={entry.timestamp}>
                                    {formatTime(entry.timestamp)}
                                </time>
                            </div>
                        </div>
                    ))
                )}
                <div ref={bottomRef} />
            </div>

            {totalPages > 1 && (
                <nav className={styles.pagination} aria-label="Log pagination">
                    <button
                        className={styles.pageBtn}
                        onClick={() => handlePageChange(p => Math.max(1, p - 1))}
                        disabled={page === 1}
                        aria-label="Previous page"
                    >
                        ‹
                    </button>

                    {pageNumbers.map((p, i) =>
                        p === "…" ? (
                            <span key={`ellipsis-${i}`} className={styles.pageEllipsis}>…</span>
                        ) : (
                            <button
                                key={p}
                                className={`${styles.pageBtn} ${p === page ? styles.pageBtnActive : ""}`}
                                onClick={() => handlePageChange(p)}
                                aria-label={`Page ${p}`}
                                aria-current={p === page ? "page" : undefined}
                            >
                                {p}
                            </button>
                        ),
                    )}

                    <button
                        className={styles.pageBtn}
                        onClick={() => handlePageChange(p => Math.min(totalPages, p + 1))}
                        disabled={page === totalPages}
                        aria-label="Next page"
                    >
                        ›
                    </button>
                </nav>
            )}
        </section>
    );
}