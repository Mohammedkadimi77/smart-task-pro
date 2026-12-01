import { DatePipe, isPlatformBrowser } from '@angular/common';
import { Component, OnDestroy, OnInit, PLATFORM_ID, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Subscription, forkJoin, interval } from 'rxjs';
import {
  EventCategoryRequest,
  EventCategoryResponse,
  EventRequest,
  EventResponse,
} from '../../core/models/event.model';
import { EventCategoryService } from '../../core/services/event-category.service';
import { EventService } from '../../core/services/event.service';
import { CountdownInfo, computeCountdown } from '../../core/utils/countdown.util';

@Component({
  selector: 'app-events-page',
  imports: [FormsModule, ReactiveFormsModule, DatePipe],
  templateUrl: './events-page.component.html',
  styleUrl: './events-page.component.scss',
})
export class EventsPageComponent implements OnInit, OnDestroy {
  private readonly fb = inject(FormBuilder);
  private readonly eventService = inject(EventService);
  private readonly categoryService = inject(EventCategoryService);
  private readonly platformId = inject(PLATFORM_ID);

  private tickerSub?: Subscription;

  protected readonly nowMs = signal(Date.now());
  protected readonly events = signal<EventResponse[]>([]);
  protected readonly categories = signal<EventCategoryResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly selectedCategoryId = signal<number | 'ALL'>('ALL');
  protected readonly upcomingOnly = signal(true);
  protected readonly searchTerm = signal('');

  protected readonly eventModalOpen = signal(false);
  protected readonly editingEventId = signal<number | null>(null);

  protected readonly categoryModalOpen = signal(false);
  protected readonly editingCategoryId = signal<number | null>(null);

  protected readonly filteredEvents = computed(() => {
    const query = this.searchTerm().trim().toLowerCase();
    const catId = this.selectedCategoryId();
    const onlyUpcoming = this.upcomingOnly();
    const currentNow = this.nowMs();

    return this.events().filter((ev) => {
      if (catId !== 'ALL' && ev.eventCategoryId !== catId) return false;
      if (onlyUpcoming && new Date(ev.eventDate).getTime() < currentNow) return false;
      if (query) {
        const hay = `${ev.title} ${ev.description ?? ''} ${ev.location ?? ''} ${ev.eventCategoryName ?? ''}`.toLowerCase();
        if (!hay.includes(query)) return false;
      }
      return true;
    });
  });

  protected readonly eventForm = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    description: [''],
    location: ['', [Validators.maxLength(200)]],
    eventDate: ['', [Validators.required]],
    eventCategoryId: [null as number | null],
  });

  protected readonly categoryForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    color: ['#4f46e5', [Validators.maxLength(20)]],
    description: ['', [Validators.maxLength(500)]],
  });

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      this.loading.set(false);
      return;
    }

    this.tickerSub = interval(1000).subscribe(() => this.nowMs.set(Date.now()));
    this.loadData();
  }

  ngOnDestroy(): void {
    this.tickerSub?.unsubscribe();
  }

  protected loadData(): void {
    this.loading.set(true);
    this.error.set(null);

    forkJoin({
      events: this.eventService.findAll(),
      categories: this.categoryService.findAll(),
    }).subscribe({
      next: ({ events, categories }) => {
        this.events.set(events);
        this.categories.set(categories);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message || 'Impossible de charger les événements.');
        this.loading.set(false);
      },
    });
  }

  protected countdownFor(eventDate: string): CountdownInfo {
    return computeCountdown(eventDate, this.nowMs());
  }

  protected openCreateEvent(): void {
    this.editingEventId.set(null);
    const defaultCat = this.selectedCategoryId() === 'ALL' ? null : (this.selectedCategoryId() as number);
    this.eventForm.reset({
      title: '',
      description: '',
      location: '',
      eventDate: '',
      eventCategoryId: defaultCat,
    });
    this.eventModalOpen.set(true);
  }

  protected openEditEvent(ev: EventResponse): void {
    this.editingEventId.set(ev.id);
    this.eventForm.reset({
      title: ev.title,
      description: ev.description ?? '',
      location: ev.location ?? '',
      eventDate: ev.eventDate.slice(0, 16),
      eventCategoryId: ev.eventCategoryId,
    });
    this.eventModalOpen.set(true);
  }

  protected saveEvent(): void {
    if (this.eventForm.invalid) {
      this.eventForm.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    const raw = this.eventForm.getRawValue();
    const payload: EventRequest = {
      title: raw.title.trim(),
      description: raw.description?.trim() || undefined,
      location: raw.location?.trim() || undefined,
      eventDate: raw.eventDate.length === 16 ? `${raw.eventDate}:00` : raw.eventDate,
      eventCategoryId: raw.eventCategoryId ? Number(raw.eventCategoryId) : null,
    };

    const id = this.editingEventId();
    const req = id ? this.eventService.update(id, payload) : this.eventService.create(payload);

    req.subscribe({
      next: () => {
        this.saving.set(false);
        this.eventModalOpen.set(false);
        this.loadData();
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(err?.error?.message || "Impossible d'enregistrer l'événement.");
      },
    });
  }

  protected deleteEvent(ev: EventResponse): void {
    this.eventService.delete(ev.id).subscribe({
      next: () => {
        this.loadData();
      },
      error: (err) =>
        this.error.set(err?.error?.message || "Impossible de supprimer l'événement."),
    });
  }

  protected openCreateCategory(): void {
    this.editingCategoryId.set(null);
    this.categoryForm.reset({ name: '', color: '#4f46e5', description: '' });
    this.categoryModalOpen.set(true);
  }

  protected openEditCategory(cat: EventCategoryResponse): void {
    this.editingCategoryId.set(cat.id);
    this.categoryForm.reset({
      name: cat.name,
      color: cat.color || '#4f46e5',
      description: cat.description || '',
    });
    this.categoryModalOpen.set(true);
  }

  protected saveCategory(): void {
    if (this.categoryForm.invalid) {
      this.categoryForm.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    const raw = this.categoryForm.getRawValue();
    const payload: EventCategoryRequest = {
      name: raw.name.trim(),
      color: raw.color,
      description: raw.description?.trim() || undefined,
    };

    const id = this.editingCategoryId();
    const req = id ? this.categoryService.update(id, payload) : this.categoryService.create(payload);

    req.subscribe({
      next: () => {
        this.saving.set(false);
        this.categoryModalOpen.set(false);
        this.loadData();
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(err?.error?.message || "Impossible d'enregistrer la catégorie.");
      },
    });
  }

  protected deleteCategory(cat: EventCategoryResponse): void {
    this.categoryService.delete(cat.id).subscribe({
      next: () => {
        if (this.selectedCategoryId() === cat.id) {
          this.selectedCategoryId.set('ALL');
        }
        this.loadData();
      },
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de supprimer la catégorie.'),
    });
  }
}
