import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddEditJobOfferComponent } from './add-edit-job-offer.component';

describe('AddEditJobOfferComponent', () => {
  let component: AddEditJobOfferComponent;
  let fixture: ComponentFixture<AddEditJobOfferComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [AddEditJobOfferComponent]
    });
    fixture = TestBed.createComponent(AddEditJobOfferComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
