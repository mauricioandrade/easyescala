import { describe, expect, it } from "vitest";
import { scheduleGrid } from "@/test/fixtures/scheduleGrid";
import { INITIAL_SELECTION, isInside, move, selectCell, selectedDays, selectionArea } from "@/utils/gridSelection";

const SIZE = { rows: 2, cols: 4 };

function press(keys: string[], extend = false) {
  return keys.reduce((state, key) => move(state, key, { ...SIZE, extend }), INITIAL_SELECTION);
}

describe("grid selection", () => {
  it("should select only the new cell when moving", () => {
    expect(press(["ArrowRight", "ArrowDown"])).toEqual({ focus: { row: 1, col: 1 }, anchor: { row: 1, col: 1 } });
  });

  it("should stop at the edges", () => {
    expect(press(["ArrowUp", "ArrowLeft"]).focus).toEqual({ row: 0, col: 0 });
    expect(press(["End", "ArrowRight", "ArrowDown", "ArrowDown"]).focus).toEqual({ row: 1, col: 3 });
  });

  it("should extend from the first cell in any direction", () => {
    const start = selectCell(INITIAL_SELECTION, { row: 1, col: 2 }, false);

    const area = selectionArea(move(start, "Home", { ...SIZE, extend: true }));

    expect(area).toEqual({ top: 1, bottom: 1, left: 0, right: 2 });
    expect(isInside(area, { row: 0, col: 1 })).toBe(false);
  });

  it("should give the selected days of each employee", () => {
    const area = selectionArea(press(["ArrowRight", "ArrowRight"], true));

    expect(selectedDays(scheduleGrid(), area).map(({ cell }) => cell.date))
      .toEqual(["2027-02-06", "2027-02-07", "2027-02-08"]);
    expect(selectedDays(scheduleGrid(), null)).toEqual([]);
  });
});
