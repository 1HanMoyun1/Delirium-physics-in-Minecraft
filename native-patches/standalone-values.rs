//! Active Ragdoll, GPL-3.0-only. Adapted from the no-game-0.9.3 kv.rs loader.
//! The input is the published replacement table, never an exported numbers file.
use super::*;

const TABLE: &str = include_str!("kv-own.txt");
static STANDALONE: AtomicBool = AtomicBool::new(false);

pub fn active() -> bool {
    STANDALONE.load(Relaxed)
}

/// Called once under NmSystem's process-wide initialization lock, before creating agents.
pub fn init() -> Result<(), &'static str> {
    if OPEN.load(Relaxed) {
        return if active() { Ok(()) } else { Err("restart to change physics profile") };
    }
    let mut values = [None; N];
    for line in TABLE.lines() {
        let mut words = line.split('#').next().unwrap_or("").split_whitespace();
        let Some(key) = words.next() else { continue };
        let i = key.parse::<usize>().map_err(|_| "bad stand-in index")?;
        let value = words.next().and_then(|s| s.parse::<f64>().ok())
            .filter(|v| v.is_finite()).ok_or("bad stand-in value")?;
        if i >= N || values[i].replace(value).is_some() || words.next().is_some() {
            return Err("unexpected stand-in entry");
        }
    }
    // 549 authored entries. Slots used only by game readers or the RDR2 solver are left at zero.
    if values.iter().flatten().count() != 549 || MAPS[0].len() != 44 + N * 13 {
        return Err("wrong stand-in table for Delirium 0.9.3");
    }
    for (i, record) in MAPS[0][44..].chunks_exact(13).enumerate() {
        let (word, short) = match (record[0] & 0x7f, values[i]) {
            (0, _) => (le(record, 1, 8), le(record, 9, 4) as u32),
            (_, None) => (0, 0),
            (2, Some(v)) => {
                let h = (v as f32).to_bits();
                (wide(h, record[5]), h)
            }
            (3, Some(v)) => (v.to_bits(), (v as f32).to_bits()),
            (_, Some(v)) => {
                let h = v as i64 as u32;
                (h as u64, h)
            }
        };
        K64[i].store(word, Relaxed);
        K32[i].store(short, Relaxed);
    }
    STANDALONE.store(true, Relaxed);
    OPEN.store(true, Relaxed);
    Ok(())
}
