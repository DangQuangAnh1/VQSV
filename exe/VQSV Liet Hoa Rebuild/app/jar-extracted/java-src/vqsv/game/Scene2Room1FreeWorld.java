/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.BichThuyHubRuntime;
import vqsv.game.BlcC1Runtime;
import vqsv.game.BlcC2Runtime;
import vqsv.game.BlcC3Runtime;
import vqsv.game.BlcC4Runtime;
import vqsv.game.Blocking;
import vqsv.game.HacThachC1Runtime;
import vqsv.game.HacThachC2Runtime;
import vqsv.game.HacThachC3Runtime;
import vqsv.game.HacThachC4Runtime;
import vqsv.game.NguyenMocC2Runtime;
import vqsv.game.NguyenMocC3Runtime;
import vqsv.game.NguyenMocC4DockRuntime;
import vqsv.game.NguyenMocC4RaceRuntime;
import vqsv.game.NguyenMocC4WestRuntime;
import vqsv.game.NguyenMocRoom0Runtime;
import vqsv.game.NguyenMocRoom1Runtime;
import vqsv.game.NguyenMocRoom2Runtime;
import vqsv.game.NguyenMocRoom3Runtime;
import vqsv.game.NiemThoC1Runtime;
import vqsv.game.NiemThoC2Runtime;
import vqsv.game.NiemThoC3Runtime;
import vqsv.game.NiemThoC4Runtime;
import vqsv.game.PhoenixC1Runtime;
import vqsv.game.PhoenixC3Runtime;
import vqsv.game.PhoenixC4Runtime;
import vqsv.game.Room0PostGroup6FreeWorld;
import vqsv.game.Sc8C1Runtime;
import vqsv.game.Sc8C2Runtime;
import vqsv.game.Sc8TomasPortalRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.T42To48EpilogueRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.XhtC1Runtime;
import vqsv.game.XhtC2Runtime;
import vqsv.game.XhtC3Runtime;
import vqsv.game.XhtC4Runtime;

final class Scene2Room1FreeWorld
implements Blocking,
SourceWorldPanelOpen {
    private final Room0PostGroup6FreeWorld thuyMoc = new Room0PostGroup6FreeWorld();
    private final XhtC1Runtime xhtC1 = new XhtC1Runtime();
    private final XhtC2Runtime xhtC2 = new XhtC2Runtime();
    private final XhtC3Runtime xhtC3 = new XhtC3Runtime();
    private final XhtC4Runtime xhtC4 = new XhtC4Runtime();
    private final T42To48EpilogueRuntime t42To48Epilogue = new T42To48EpilogueRuntime();
    private final Sc8TomasPortalRuntime sc8TomasPortal = new Sc8TomasPortalRuntime();
    private final Sc8C1Runtime sc8C1 = new Sc8C1Runtime(this.sc8TomasPortal);
    private final Sc8C2Runtime sc8C2 = new Sc8C2Runtime();
    private final BichThuyHubRuntime hub = new BichThuyHubRuntime(this.xhtC1);
    private final NguyenMocRoom0Runtime nguyenMocRoom0 = new NguyenMocRoom0Runtime();
    private final NguyenMocRoom1Runtime nguyenMocRoom1 = new NguyenMocRoom1Runtime();
    private final NguyenMocRoom2Runtime nguyenMocRoom2 = new NguyenMocRoom2Runtime();
    private final NguyenMocRoom3Runtime nguyenMocRoom3 = new NguyenMocRoom3Runtime();
    private final NguyenMocC4WestRuntime nguyenMocC4West = new NguyenMocC4WestRuntime();
    private final NguyenMocC4DockRuntime nguyenMocC4Dock = new NguyenMocC4DockRuntime();
    private final NguyenMocC4RaceRuntime nguyenMocC4Race = new NguyenMocC4RaceRuntime();
    private final HacThachC1Runtime hacThachC1 = new HacThachC1Runtime();
    private final HacThachC2Runtime hacThachC2 = new HacThachC2Runtime();
    private final HacThachC3Runtime hacThachC3 = new HacThachC3Runtime();
    private final HacThachC4Runtime hacThachC4 = new HacThachC4Runtime();
    private final NiemThoC4Runtime niemThoC4 = new NiemThoC4Runtime(this.xhtC2);
    private final NiemThoC3Runtime niemThoC3 = new NiemThoC3Runtime();
    private final NiemThoC2Runtime niemThoC2 = new NiemThoC2Runtime();
    private final NiemThoC1Runtime niemThoC1 = new NiemThoC1Runtime(this.xhtC3);
    private final NguyenMocC3Runtime nguyenMocC3 = new NguyenMocC3Runtime();
    private final NguyenMocC2Runtime nguyenMocC2 = new NguyenMocC2Runtime();
    private final BlcC4Runtime blcC4 = new BlcC4Runtime(this.xhtC4);
    private final BlcC3Runtime blcC3 = new BlcC3Runtime();
    private final BlcC2Runtime blcC2 = new BlcC2Runtime();
    private final BlcC1Runtime blcC1 = new BlcC1Runtime(this.xhtC4, this.sc8TomasPortal);
    private final PhoenixC4Runtime phoenixC4 = new PhoenixC4Runtime();
    private final PhoenixC3Runtime phoenixC3 = new PhoenixC3Runtime();
    private final PhoenixC1Runtime phoenixC1 = new PhoenixC1Runtime();

    Scene2Room1FreeWorld() {
    }

    static boolean blocksPanel(VqsvGameRuntime.Scene scene) {
        Blocking blocking = (Blocking)scene.session.runtime.activity;
        return blocking instanceof Scene2Room1FreeWorld && (((Scene2Room1FreeWorld)blocking).xhtC1.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).xhtC2.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).xhtC3.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).xhtC4.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).t42To48Epilogue.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).sc8C1.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).sc8C2.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).nguyenMocC4Dock.blocksPanelForAtomicDeparture() || ((Scene2Room1FreeWorld)blocking).niemThoC3.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).blcC4.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).blcC3.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).blcC2.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).blcC1.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).phoenixC4.blocksPanelForAtomicEvent() || ((Scene2Room1FreeWorld)blocking).phoenixC3.blocksPanelForAtomicEvent());
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!(this.blcC4.blocksPanelForAtomicEvent() || this.xhtC1.blocksPanelForAtomicEvent() || this.xhtC2.blocksPanelForAtomicEvent() || this.xhtC3.blocksPanelForAtomicEvent() || this.xhtC4.blocksPanelForAtomicEvent())) {
            XhtC1Runtime.reconcileLegacyProgress(scene);
            XhtC2Runtime.reconcileLegacyProgress(scene);
            XhtC3Runtime.reconcileLegacyProgress(scene);
            XhtC4Runtime.reconcileLegacyProgress(scene);
            T42To48EpilogueRuntime.reconcileLegacyProgress(scene);
        }
        if (this.xhtC1.owns(scene)) {
            return this.xhtC1.tick(scene);
        }
        if (this.xhtC2.owns(scene)) {
            return this.xhtC2.tick(scene);
        }
        if (this.xhtC3.owns(scene)) {
            return this.xhtC3.tick(scene);
        }
        if (this.t42To48Epilogue.owns(scene)) {
            return this.t42To48Epilogue.tick(scene);
        }
        if (this.sc8C2.owns(scene)) {
            return this.sc8C2.tick(scene);
        }
        if (this.sc8C1.owns(scene)) {
            return this.sc8C1.tick(scene);
        }
        if (this.xhtC4.owns(scene)) {
            return this.xhtC4.tick(scene);
        }
        if (this.blcC4.owns(scene)) {
            return this.blcC4.tick(scene);
        }
        if (this.blcC3.owns(scene)) {
            return this.blcC3.tick(scene);
        }
        if (this.blcC2.owns(scene)) {
            return this.blcC2.tick(scene);
        }
        if (this.blcC1.owns(scene)) {
            return this.blcC1.tick(scene);
        }
        if (this.phoenixC4.owns(scene)) {
            return this.phoenixC4.tick(scene);
        }
        if (this.phoenixC3.owns(scene)) {
            return this.phoenixC3.tick(scene);
        }
        if (this.phoenixC1.owns(scene)) {
            return this.phoenixC1.tick(scene);
        }
        if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 0) {
            return this.nguyenMocRoom0.tick(scene);
        }
        if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 1) {
            return this.nguyenMocRoom1.tick(scene);
        }
        if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 2) {
            return this.nguyenMocRoom2.tick(scene);
        }
        if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 3) {
            return this.nguyenMocRoom3.tick(scene);
        }
        if (this.nguyenMocC4West.owns(scene)) {
            return this.nguyenMocC4West.tick(scene);
        }
        if (this.nguyenMocC4Dock.owns(scene)) {
            return this.nguyenMocC4Dock.tick(scene);
        }
        if (this.nguyenMocC4Race.owns(scene)) {
            return this.nguyenMocC4Race.tick(scene);
        }
        if (this.hacThachC1.owns(scene)) {
            return this.hacThachC1.tick(scene);
        }
        if (this.hacThachC2.owns(scene)) {
            return this.hacThachC2.tick(scene);
        }
        if (this.hacThachC3.owns(scene)) {
            return this.hacThachC3.tick(scene);
        }
        if (this.hacThachC4.owns(scene)) {
            return this.hacThachC4.tick(scene);
        }
        if (this.niemThoC4.owns(scene)) {
            return this.niemThoC4.tick(scene);
        }
        if (this.niemThoC3.owns(scene)) {
            return this.niemThoC3.tick(scene);
        }
        if (this.niemThoC2.owns(scene)) {
            return this.niemThoC2.tick(scene);
        }
        if (this.niemThoC1.owns(scene)) {
            return this.niemThoC1.tick(scene);
        }
        if (this.nguyenMocC3.owns(scene)) {
            return this.nguyenMocC3.tick(scene);
        }
        if (this.nguyenMocC2.owns(scene)) {
            return this.nguyenMocC2.tick(scene);
        }
        if (Room0PostGroup6FreeWorld.owns(scene)) {
            return this.thuyMoc.tick(scene);
        }
        return this.hub.tick(scene);
    }
}

