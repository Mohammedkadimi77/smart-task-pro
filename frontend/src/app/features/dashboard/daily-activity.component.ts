import { DatePipe, isPlatformBrowser } from '@angular/common';
import { Component, OnInit, PLATFORM_ID, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DailyProgressResponse, DailyTaskResponse } from '../../core/models/daily-task.model';
import { DailyTaskService } from '../../core/services/daily-task.service';

interface HeatmapCell {
  isoDate: string;
  inRange: boolean;
  totalTasks: number;
  completedTasks: number;
  percentage: number;
  level: number;
  tooltip: string;
}

interface MonthLabel {
  label: string;
  colIndex: number;
}

const MONTH_NAMES = [
  'Jan',
  'Fév',
  'Mar',
  'Avr',
  'Mai',
  'Juin',
  'Juil',
  'Août',
  'Sep',
  'Oct',
  'Nov',
  'Déc',
];

function toIsoDate(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

@Component({
  selector: 'app-daily-activity',
  imports: [FormsModule, DatePipe],
  templateUrl: './daily-activity.component.html',
  styleUrl: './daily-activity.component.scss',
})
export class DailyActivityComponent implements OnInit {
  private readonly dailyTaskService = inject(DailyTaskService);
  private readonly platformId = inject(PLATFORM_ID);

  private readonly currentYear = new Date().getFullYear();
  protected readonly availableYears = [this.currentYear, this.currentYear - 1, this.currentYear - 2];
  protected readonly selectedYear = signal(this.currentYear);
  protected readonly selectedDate = signal(toIsoDate(new Date()));

  protected readonly progressMap = signal<Record<string, DailyProgressResponse>>({});
  protected readonly dayTasks = signal<DailyTaskResponse[]>([]);
  protected readonly loadingDay = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected newTaskTitle = '';

  protected readonly totalCompletedInYear = computed(() =>
    Object.values(this.progressMap()).reduce((acc, item) => acc + item.completedTasks, 0)
  );

  protected readonly selectedDayStats = computed(() => {
    const tasks = this.dayTasks();
    const total = tasks.length;
    const completed = tasks.filter((t) => t.completed).length;
    const percentage = total === 0 ? 0 : Math.round((completed * 100) / total);
    let level = 0;
    if (completed > 0) {
      if (percentage <= 25) level = 1;
      else if (percentage <= 50) level = 2;
      else if (percentage <= 75) level = 3;
      else if (percentage < 100) level = 4;
      else level = 5;
    }
    return { total, completed, percentage, level };
  });

  protected readonly calendarData = computed(() => {
    const year = this.selectedYear();
    const start = new Date(year, 0, 1);
    const end = new Date(year, 11, 31);
    const gridStart = new Date(start);
    gridStart.setDate(start.getDate() - start.getDay());

    const map = this.progressMap();
    const cells: HeatmapCell[] = [];
    const months: MonthLabel[] = [];
    let lastMonth = -1;

    const cursor = new Date(gridStart);
    let index = 0;
    while (cursor <= end || index % 7 !== 0) {
      const colIndex = Math.floor(index / 7);
      const inRange = cursor.getFullYear() === year;
      const isoDate = toIsoDate(cursor);

      if (inRange && index % 7 === 0 && cursor.getMonth() !== lastMonth) {
        lastMonth = cursor.getMonth();
        months.push({ label: MONTH_NAMES[lastMonth], colIndex });
      }

      const progress = map[isoDate];
      const totalTasks = progress?.totalTasks ?? 0;
      const completedTasks = progress?.completedTasks ?? 0;
      const percentage = progress?.completionPercentage ?? 0;
      const level = progress?.level ?? 0;
      const formattedDate = `${String(cursor.getDate()).padStart(2, '0')}/${String(
        cursor.getMonth() + 1
      ).padStart(2, '0')}/${cursor.getFullYear()}`;
      const tooltip =
        totalTasks > 0
          ? `${formattedDate} : ${completedTasks}/${totalTasks} réalisées (${percentage}%)`
          : `${formattedDate} : Aucune tâche planifiée`;

      cells.push({ isoDate, inRange, totalTasks, completedTasks, percentage, level, tooltip });
      cursor.setDate(cursor.getDate() + 1);
      index++;
    }

    const weekCount = Math.ceil(cells.length / 7);
    return { cells, months, weekCount };
  });

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }
    this.loadYearProgress();
    this.loadDayTasks(this.selectedDate());
  }

  protected selectYear(year: number): void {
    this.selectedYear.set(year);
    const today = new Date();
    const nextDate =
      year === today.getFullYear() ? toIsoDate(today) : `${year}-01-01`;
    this.selectedDate.set(nextDate);
    this.loadYearProgress();
    this.loadDayTasks(nextDate);
  }

  protected selectDate(isoDate: string): void {
    if (!isoDate) return;
    this.selectedDate.set(isoDate);
    const targetYear = Number(isoDate.slice(0, 4));
    if (this.availableYears.includes(targetYear) && targetYear !== this.selectedYear()) {
      this.selectedYear.set(targetYear);
      this.loadYearProgress();
    }
    this.loadDayTasks(isoDate);
  }

  protected addDailyTask(): void {
    const title = this.newTaskTitle.trim();
    if (!title) return;

    this.saving.set(true);
    this.error.set(null);
    const date = this.selectedDate();

    this.dailyTaskService.create({ title, taskDate: date, completed: false }).subscribe({
      next: (created) => {
        this.newTaskTitle = '';
        this.saving.set(false);
        this.dayTasks.update((list) => [...list, created]);
        this.loadYearProgress();
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(err?.error?.message || "Impossible d'ajouter la tâche du jour.");
      },
    });
  }

  protected toggleDailyTask(task: DailyTaskResponse): void {
    this.dailyTaskService.toggleComplete(task.id).subscribe({
      next: (updated) => {
        this.dayTasks.update((list) => list.map((t) => (t.id === updated.id ? updated : t)));
        this.loadYearProgress();
      },
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de mettre à jour la tâche.'),
    });
  }

  protected deleteDailyTask(task: DailyTaskResponse): void {
    this.dailyTaskService.delete(task.id).subscribe({
      next: () => {
        this.dayTasks.update((list) => list.filter((t) => t.id !== task.id));
        this.loadYearProgress();
      },
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de supprimer la tâche.'),
    });
  }

  private loadYearProgress(): void {
    const year = this.selectedYear();
    this.dailyTaskService.getProgress(`${year}-01-01`, `${year}-12-31`).subscribe({
      next: (items) => {
        const record: Record<string, DailyProgressResponse> = {};
        for (const item of items) {
          record[item.date] = item;
        }
        this.progressMap.set(record);
      },
      error: (err) =>
        this.error.set(err?.error?.message || "Impossible de charger l'historique d'activité."),
    });
  }

  private loadDayTasks(isoDate: string): void {
    this.loadingDay.set(true);
    this.dailyTaskService.findByDate(isoDate).subscribe({
      next: (items) => {
        this.dayTasks.set(items);
        this.loadingDay.set(false);
      },
      error: (err) => {
        this.loadingDay.set(false);
        this.error.set(err?.error?.message || 'Impossible de charger les tâches du jour.');
      },
    });
  }
}
