.PHONY: all pdf clean distclean help

LATEX = pdflatex
LATEX_FLAGS = -interaction=nonstopmode -file-line-error

# Fichier principal
TARGET = report
SOURCE = $(TARGET).tex
OUTPUT = $(TARGET).pdf

# Fichiers temporaires à nettoyer
TEMP_FILES = *.aux *.log *.out *.toc *.fls *.fdb_latexmk

# Cible par défaut : nettoyer et générer le PDF
all: clean $(OUTPUT)

# Générer le PDF
pdf: $(OUTPUT)

$(OUTPUT): $(SOURCE)
	$(LATEX) $(LATEX_FLAGS) $(SOURCE) > /dev/null 2>&1
	$(LATEX) $(LATEX_FLAGS) $(SOURCE) > /dev/null 2>&1
	@echo "✓ PDF généré : $(OUTPUT)"

# Nettoyer les fichiers temporaires
clean:
	rm -f $(TEMP_FILES)
	@echo "✓ Fichiers temporaires supprimés"

# Nettoyer complètement (y compris le PDF)
distclean: clean
	rm -f $(OUTPUT)
	@echo "✓ Tous les fichiers générés supprimés"

# Afficher l'aide
help:
	@echo "Cibles disponibles :"
	@echo "  make           - Nettoyer et générer le PDF (par défaut)"
	@echo "  make pdf       - Générer le PDF sans nettoyer"
	@echo "  make clean     - Supprimer les fichiers temporaires"
	@echo "  make distclean - Supprimer tous les fichiers générés"
	@echo "  make help      - Afficher cette aide"
