import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TableShape } from './table-shape';

describe('TableShape', () => {
  let fixture: ComponentFixture<TableShape>;
  let drawing: HTMLElement;

  beforeEach(() => {
    fixture = TestBed.createComponent(TableShape);
    drawing = fixture.nativeElement;
  });

  it('draws one chair per seat and marks the taken ones', async () => {
    fixture.componentRef.setInput('seats', 5);
    fixture.componentRef.setInput('taken', 3);
    await fixture.whenStable();

    expect(drawing.querySelectorAll('.chair').length).toBe(5);
    expect(drawing.querySelectorAll('.chair.taken').length).toBe(3);
  });

  it('shows the table number only when there is one', async () => {
    fixture.componentRef.setInput('seats', 2);
    await fixture.whenStable();
    expect(drawing.querySelector('text')).toBeNull();

    fixture.componentRef.setInput('number', 4);
    await fixture.whenStable();
    expect(drawing.querySelector('text')?.textContent).toBe('4');
  });
});
