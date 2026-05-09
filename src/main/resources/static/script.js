//KATEGORIE- zobrazit viac tlacidlo
let showMore = false;
let showMoreButton = document.getElementById("show-more-btn");
if(showMoreButton){
    document.getElementById("show-more-btn").addEventListener("click", function () {
        const hiddenCategories = document.querySelectorAll('.hidden-category');

        hiddenCategories.forEach(category => {
            category.style.display = showMore ? "none" : "block";
        });

        if(!showMore){
            document.getElementById("show-more-btn").textContent="Zobraziť menej";
        } else{
            document.getElementById("show-more-btn").textContent="Zobraziť viac";
        }

        showMore = !showMore;
    });
}

function updateHiddenFields(multiSelect) {
    selectElement.querySelectorAll('input[type="hidden"]').forEach(input => input.remove());

    multiSelect.selectedItems.forEach(item => {
        const hiddenInput = document.createElement('input');
        hiddenInput.type = 'hidden';
        hiddenInput.name = 'tagIds[]';
        hiddenInput.value = item.value;
        selectElement.appendChild(hiddenInput);
    });

    updateMultiSelectHeader(multiSelect);
}

function updateMultiSelectHeader(multiSelect) {
    const header = multiSelect.element.querySelector('.multi-select-header');
    const headerOptions = header.querySelectorAll('.multi-select-header-option');
    const placeholder = multiSelect.placeholder;

    headerOptions.forEach(option => option.remove());

    if (multiSelect.selectedItems.length > 0) {
        multiSelect.selectedItems.forEach(item => {
            const headerOption = document.createElement('span');
            headerOption.classList.add('multi-select-header-option');
            headerOption.setAttribute('data-value', item.value);
            headerOption.textContent = item.text;
            header.appendChild(headerOption);
        });
    } else {
        const placeholderSpan = document.createElement('span');
        placeholderSpan.classList.add('multi-select-header-placeholder');
        placeholderSpan.textContent = placeholder;
        header.appendChild(placeholderSpan);
    }
}

