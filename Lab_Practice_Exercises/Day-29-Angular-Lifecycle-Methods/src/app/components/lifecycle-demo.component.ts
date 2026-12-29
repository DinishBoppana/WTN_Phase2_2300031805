import {
  Component, Input, OnChanges, OnInit, DoCheck,
  AfterContentInit, AfterContentChecked, AfterViewInit,
  AfterViewChecked, OnDestroy, SimpleChanges,
} from '@angular/core';

@Component({
  selector: 'app-lifecycle-demo',
  standalone: true,
  template: `<p>Tracking: {{ studentName }} | Records: {{ records.length }}</p>`,
})
export class LifecycleDemoComponent
  implements OnChanges, OnInit, DoCheck, AfterContentInit,
             AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy {
  @Input() studentName = '';
  records: string[] = [];
  private timerId?: ReturnType<typeof setInterval>;

  ngOnChanges(changes: SimpleChanges): void { console.log('1. ngOnChanges', changes['studentName']?.currentValue); }
  ngOnInit(): void {
    console.log('2. ngOnInit');
    this.records = ['Aarav', 'Priya', 'Kiran'];
    this.timerId = setInterval(() => console.log('tick'), 30000);
  }
  ngDoCheck(): void { console.log('3. ngDoCheck'); }
  ngAfterContentInit(): void { console.log('4. ngAfterContentInit'); }
  ngAfterContentChecked(): void { console.log('5. ngAfterContentChecked'); }
  ngAfterViewInit(): void { console.log('6. ngAfterViewInit'); }
  ngAfterViewChecked(): void { console.log('7. ngAfterViewChecked'); }
  ngOnDestroy(): void {
    console.log('8. ngOnDestroy');
    if (this.timerId) clearInterval(this.timerId);
  }
}
