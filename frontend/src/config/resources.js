export const CATEGORIES = [
  { value: 'NAUKA', label: 'Nauka' },
  { value: 'SPORT', label: 'Sport' },
  { value: 'PRACA_TWORCZA', label: 'Praca twórcza' },
  { value: 'ODPOCZYNEK', label: 'Odpoczynek' },
  { value: 'INNE', label: 'Inne' },
];

const PRIORITIES = [
  { value: 'LOW', label: 'Niski' },
  { value: 'MEDIUM', label: 'Średni' },
  { value: 'HIGH', label: 'Wysoki' },
];

const GOAL_TYPES = [
  { value: 'SHORT_TERM', label: 'Krótkoterminowy' },
  { value: 'LONG_TERM', label: 'Długoterminowy' },
];

export const RESOURCES = {
  tasks: {
    path: '/tasks',
    title: 'Zadania',
    sort: { by: 'deadline', direction: 'asc' },
    fields: [
      { name: 'title', label: 'Tytuł', type: 'text', required: true },
      { name: 'description', label: 'Opis', type: 'textarea', list: false },
      { name: 'category', label: 'Kategoria', type: 'select', options: CATEGORIES },
      { name: 'priority', label: 'Priorytet', type: 'select', options: PRIORITIES },
      { name: 'deadline', label: 'Termin', type: 'date' },
      { name: 'goalId', label: 'Cel', type: 'relation', source: '/goals', labelKey: 'title' },
    ],
  },
  goals: {
    path: '/goals',
    title: 'Cele',
    sort: { by: 'deadline', direction: 'asc' },
    fields: [
      { name: 'title', label: 'Tytuł', type: 'text', required: true },
      { name: 'description', label: 'Opis', type: 'textarea', list: false },
      { name: 'type', label: 'Typ', type: 'select', options: GOAL_TYPES, required: true },
      { name: 'targetMetric', label: 'Metryka celu', type: 'text' },
      { name: 'deadline', label: 'Termin', type: 'date' },
    ],
  },
  timeBlocks: {
    path: '/time-blocks',
    title: 'Bloki czasowe',
    sort: { by: ['date', 'startTime'], direction: 'desc' },
    fields: [
      { name: 'date', label: 'Data', type: 'date', required: true },
      { name: 'startTime', label: 'Początek', type: 'time', required: true },
      { name: 'endTime', label: 'Koniec', type: 'time', required: true },
      { name: 'category', label: 'Kategoria', type: 'select', options: CATEGORIES, required: true },
      { name: 'taskId', label: 'Zadanie', type: 'relation', source: '/tasks', labelKey: 'title' },
    ],
  },
  activityLogs: {
    path: '/activity-logs',
    title: 'Aktywności',
    sort: { by: 'date', direction: 'desc' },
    fields: [
      { name: 'date', label: 'Data', type: 'date', required: true },
      { name: 'durationMinutes', label: 'Czas (min)', type: 'number', min: 1, required: true },
      { name: 'category', label: 'Kategoria', type: 'select', options: CATEGORIES, required: true },
            { name: 'taskId', label: 'Zadanie', type: 'relation', source: '/tasks', labelKey: 'title' },
    ],
  },
};