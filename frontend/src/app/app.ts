import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

/** The frame of every page. The router shows the current page inside it. */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {}
