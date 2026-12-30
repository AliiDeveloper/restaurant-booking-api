import { Component, computed, input } from '@angular/core';

const CHAIR_SPACE = 26;

/** Draws a table seen from above, with one chair per seat. The text next to it says the same. */
@Component({
  selector: 'app-table-shape',
  templateUrl: './table-shape.html',
  styleUrl: './table-shape.css',
})
export class TableShape {
  readonly seats = input.required<number>();

  /** How many of the chairs are taken. */
  readonly taken = input(0);

  /** The number of the table, if it is known. */
  readonly number = input<number>();

  /** Half of the chairs go above the table and half below. */
  protected readonly chairs = computed(() =>
    Array.from({ length: this.seats() }, (_, index) => ({
      x: Math.floor(index / 2) * CHAIR_SPACE + 6,
      y: index % 2 === 0 ? 0 : 54,
      taken: index < this.taken(),
    })),
  );

  protected readonly width = computed(() => Math.ceil(this.seats() / 2) * CHAIR_SPACE + 4);
}
