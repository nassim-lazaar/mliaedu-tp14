from pathlib import Path
images = [('01-liste.png', 'Liste initiale des comptes'), ('02-ajout.png', 'Ajout d’un compte épargne'), ('03-apres-ajout.png', 'Liste actualisée après création'), ('04-confirmation.png', 'Confirmation de suppression'), ('05-apres-suppression.png', 'Liste actualisée après suppression')]
for name, _ in images:
    assert (Path('docs/screenshots') / name).is_file(), name
readme = Path('README.md')
text = readme.read_text()
start, end = '<!-- SCREENSHOTS:START -->', '<!-- SCREENSHOTS:END -->'
section = '\n\n'.join(f'### {title}\n\n<img src="docs/screenshots/{name}" width="320" alt="{title}" />' for name, title in images)
text = text.split(start)[0] + start + '\n' + section + '\n' + end + text.split(end)[1]
readme.write_text(text)
