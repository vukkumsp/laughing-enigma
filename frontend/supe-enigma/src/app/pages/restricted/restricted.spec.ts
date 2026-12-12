import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Restricted } from './restricted';

describe('Restricted', () => {
  let component: Restricted;
  let fixture: ComponentFixture<Restricted>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Restricted],
    }).compileComponents();

    fixture = TestBed.createComponent(Restricted);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
