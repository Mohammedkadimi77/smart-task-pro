import { isPlatformBrowser } from '@angular/common';
import { Component, OnInit, PLATFORM_ID, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoryRequest, CategoryResponse } from '../../core/models/category.model';
import { CategoryService } from '../../core/services/category.service';

@Component({
  selector: 'app-categories-page',
  imports: [ReactiveFormsModule],
  templateUrl: './categories-page.component.html',
  styleUrl: './categories-page.component.scss',
})
export class CategoriesPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly categoryService = inject(CategoryService);
  private readonly platformId = inject(PLATFORM_ID);

  protected readonly categories = signal<CategoryResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly modalOpen = signal(false);
  protected readonly editingId = signal<number | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    color: ['#4f46e5', [Validators.maxLength(20)]],
    description: ['', [Validators.maxLength(500)]],
  });

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      this.loading.set(false);
      return;
    }
    this.loadCategories();
  }

  protected loadCategories(): void {
    this.loading.set(true);
    this.error.set(null);
    this.categoryService.findAll().subscribe({
      next: (data) => {
        this.categories.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message || 'Impossible de charger les catégories.');
        this.loading.set(false);
      },
    });
  }

  protected openCreateModal(): void {
    this.editingId.set(null);
    this.form.reset({ name: '', color: '#4f46e5', description: '' });
    this.modalOpen.set(true);
  }

  protected openEditModal(category: CategoryResponse): void {
    this.editingId.set(category.id);
    this.form.reset({
      name: category.name,
      color: category.color || '#4f46e5',
      description: category.description || '',
    });
    this.modalOpen.set(true);
  }

  protected closeModal(): void {
    this.modalOpen.set(false);
  }

  protected saveCategory(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const raw = this.form.getRawValue();
    const payload: CategoryRequest = {
      name: raw.name.trim(),
      color: raw.color,
      description: raw.description?.trim() || undefined,
    };

    const id = this.editingId();
    const req = id ? this.categoryService.update(id, payload) : this.categoryService.create(payload);

    req.subscribe({
      next: () => {
        this.saving.set(false);
        this.modalOpen.set(false);
        this.loadCategories();
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(err?.error?.message || "Impossible d'enregistrer la catégorie.");
      },
    });
  }

  protected deleteCategory(category: CategoryResponse): void {
    this.categoryService.delete(category.id).subscribe({
      next: () => {
        this.categories.update((list) => list.filter((c) => c.id !== category.id));
      },
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de supprimer la catégorie.'),
    });
  }
}
