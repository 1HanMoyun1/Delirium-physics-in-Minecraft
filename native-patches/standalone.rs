//! Active Ragdoll, GPL-3.0-only. A complete, game-independent profile for the patched SDK.
//! See standalone/README.md for the replacement character, numbers and task settings.
use crate::{character::Character, fail, NmBuild, NM_E_PARSE, NM_E_STATE, TP};
use delirium::nmrs;
use std::ptr::null_mut;

/// Same ownership as nm_build_load. The host must choose its profile before starting physics.
#[unsafe(no_mangle)]
pub extern "C" fn nm_build_standalone() -> *mut NmBuild {
    let character = match Character::parse(include_str!("homer-own.json")) {
        Ok(c) => c,
        Err(e) => {
            fail(NM_E_PARSE, format!("standalone character: {e}"));
            return null_mut();
        }
    };
    if let Err(e) = delirium_data::kv::standalone::init() {
        fail(NM_E_STATE, e);
        return null_mut();
    }
    let (joints, parts, masses, collisions) = character.asset();
    nmrs::set(nmrs::HOMER, joints, parts, masses, collisions);
    let tasks = delirium_data::taskparams::read(include_str!("taskparams-own.txt"));
    *TP.write().unwrap_or_else(|e| e.into_inner()) = Some(tasks);
    let Some((build, frames)) = character.build() else {
        fail(NM_E_PARSE, "standalone character has no build");
        return null_mut();
    };
    Box::into_raw(Box::new(NmBuild { build, frames, scale: 1.0, tune: vec![] }))
}
