var comboQuantityArray = [];
var SearchChips = [];
var ProductImageCollection = [];
function createKeywords(inputStrings) {
    const result = [];
    inputStrings.forEach(str => {
        const lowercaseName = str.toLowerCase();
        for (let i = 1; i <= lowercaseName.length; i++) {
            result.push(lowercaseName.slice(0, i));
        }
        // Generate substrings for each individual word
        const words = lowercaseName.split(' ');
        for (let i = 0; i < words.length; i++) {
            const word = words[i];
            for (let j = 1; j <= word.length; j++) {
                result.push(word.slice(0, j));
            }
        }

    });

    return result;
}

function clickToAddComboQuantity() {
    var quantityCombo = document.getElementById('quantityCombo').value;
    var quantityDiscount = document.getElementById('quantityDiscount').value;

    if (quantityCombo !== '' && quantityDiscount !== '') {
        var numCombo = Number(quantityCombo);
        var numDiscount = Number(quantityDiscount);

        if (numCombo > 0 && numDiscount < 100) {
            comboQuantityArray.push({
                quantity: numCombo,
                discount: numDiscount
            });
            renderTableComboQuantity(comboQuantityArray);
            document.getElementById('quantityCombo').focus()
            document.getElementById('quantityCombo').value = '';
            document.getElementById('quantityDiscount').value = '';
        } else {
            if (numCombo <= 0) {
                swal("Please enter a valid quantity");
            }
            if (numDiscount < 0 || numDiscount > 100) {
                swal("Discount should be between 0 and 100");
            }
        }
    } else {
        swal("Please fill both quantity and discount");
    }
}
// Function to handle input events on quantity and discount fields
function handleInputEvent(event) {
    var inputValue = event.target.value;

    // Check if the input value is not a number
    if (isNaN(inputValue)) {
        // If it's not a number, show an alert
        swal("Please enter a valid number");
        // Remove non-numeric characters from the input value
        event.target.value = inputValue.replace(/[^\d]/g, '');
    }
}
function renderTableComboQuantity(comboQuantityArray) {
    if (comboQuantityArray.length !== 0) {
        document.getElementById('renderTableOfCombo').classList.remove('d-none');
    } else {
        document.getElementById('renderTableOfCombo').classList.add('d-none');
    }
    var renderElement = document.getElementById('renderComboQuantityDiscount');
    renderElement.innerHTML = '';

    comboQuantityArray.forEach((data, index) => {
        var row = document.createElement('tr');
        row.id = `${index}-row`;
        row.innerHTML = `
            <td>${data.quantity}</td>
            <td>${data.discount}</td>
            <td>
                <button type="button" class="btn btn-sm border-0 shadow-none p-0 rounded-0" onclick="clickToRemoveItemOfComboQuantity(${index})">
                    <i class="fas fa-xmark fa-sm p-1"></i>
                </button>
            </td>
        `;
        renderElement.appendChild(row);
    });
}

function clickToRemoveItemOfComboQuantity(index) {
    comboQuantityArray.splice(index, 1);
    renderTableComboQuantity(comboQuantityArray);
}

function uploadProducts(inputField, iconLoading) {
    var input = document.getElementById(inputField);
    var files = input.files;
    $('#scroll-pimages-chips').empty();
    document.getElementById(iconLoading).innerHTML = '<i class="fas fa-spinner fa-spin mx-2" ></i> Uploading..';
    if (files.length >= 5) {
        console.log(files.length);
        swal('You may upload up to five product images.');
        ProductImageCollection = [];
        renderImages(ProductImageCollection);
        document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
        return;
    } else {

        for (let i = 0; i < files.length; i++) {
            const file = files[i];
            // Check if file is an image
            if (!file.type.startsWith('image/')) {
                swal('File is not an image');
                document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
                continue;
            }
            // Check file size
            if (file.size > 1024 * 1024) {
                swal('File size exceeds 1MB limit');
                document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
                continue;
            }
            // Upload file to Firebase Storage
            const storageRef = firebase.storage().ref();
            const imageRef = storageRef.child('HKSProducts/' + file.name);
            const uploadTask = imageRef.put(file);

            uploadTask.then((snapshot) => {
                snapshot.ref.getDownloadURL().then((downloadURL) => {
                    ProductImageCollection.push(downloadURL);
                    renderImages(ProductImageCollection)
                });

                document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
            }).catch((error) => {
                document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
                swal('Error uploading image:', error.message);
            });
        }
    }

}
function renderImages(ProductImageCollection) {
    $('#scroll-pimages-chips').empty();

    if (ProductImageCollection.length === 0) {
        document.getElementById("scroll-pimages-chips").classList.add(`d-none`);
        document.getElementById("scroll-pimages").classList.add(`d-none`);
    } else {
        document.getElementById("scroll-pimages").classList.remove(`d-none`);
        document.getElementById("scroll-pimages-chips").classList.remove(`d-none`);
    }
    ProductImageCollection.forEach((downloadURL, index) => {
        $('#scroll-pimages-chips').append(`
            <div class="mx-2" style="position:relative;" >
                <img style="width: 125px; height: 125px; border-radius: 1px; object-fit: cover; border: 1px solid black; padding: 5px;"
                    src="${downloadURL}"
                    alt="">
                <button onclick="clickToRemoveImage(${index})" type="button" class="btn btn-danger btn-sm p-0 shadow-lg " style="position: absolute; width: 25px; height: 25px;  top: -10px; right: -10px; border-radius: 1px;">
                    <i class="text-white fas fa-xmark p-1" style="font-size: 15px; font-weight: 900;"></i>
                </button>
            </div>
        `);
    })
}
function clickToRemoveImage(index) {
    ProductImageCollection.splice(index, 1);
    renderImages(ProductImageCollection)
}

const productImagesScroll = document.getElementById('scroll-pimages-chips');

function scrollProductImages(scrollAmount) {
    productImagesScroll.scrollBy({ left: scrollAmount, behavior: 'smooth' });
}


function clickToAddChip() {
    if ($("#searchInput").val() !== '') {
        makeChip($("#searchInput").val());
    }

    document.getElementById("searchInput").focus();
    $("#searchInput").val('')
}
var chipAddition = '<button aria-label="remove this chip"><i class="fa-solid fa-xmark"></i></button>';

$(document).ready(function () {
    //   updateLimiter();

    $('div.chips_input > div.inner').click(function () {
        $(this).find('input').focus();
    });

    $('div.chips_input > div.inner > input').keydown(function (e) {
        if (e.which == 13 || e.which == 9 || e.which == 188) {
            e.preventDefault();

            var value = $(this).val();

            if (e.which == 188) {
                value = value.substring(0, value.length - 1)
            }

            var matches = 0;
            $('div.chips_input > div.inner > span').each(function () {
                var other = $(this).html().substring(0, $(this).html().length - chipAddition.length);
                // console.log(other, escapeHtml(value));
                if (other.replaceAll(' ', '') == escapeHtml(value.replaceAll(' ', ''))) {
                    matches++;
                }
            });


            if (matches == 0 && value.replace(/\s/g, '').length > 0) {
                if ($('div.chips_input').attr('data-limit') !== 'undefined' && $('div.chips_input').attr('data-limit') !== false && $('div.chips_input > div.inner > span').length != $('div.chips_input').attr('data-limit')) {
                    makeChip($(this).val());
                }
            }
            $(this).val('');
        } else if (e.which == 8 && $(this).val().length == 0) {
            $('div.chips_input > div.inner > span:last-of-type').remove();
            //   updateLimiter();
        }
    });

    $(document).on('click', 'div.chips_input > div.inner > span > button', function () {
        $(this).parent().remove();
        var removedChip = $(this).parent().text().trim();
        var removedChipIndex = SearchChips.indexOf(removedChip);

        if (removedChipIndex !== -1) {
            SearchChips.splice(removedChipIndex, 1);
        } else {
            console.log("Chip not found in the array:", removedChip);
        }
    });
});


function makeChip(string) {
    if (!SearchChips.includes(string)) {
        SearchChips.push(string);
    }
    console.log(SearchChips)
    $('div.chips_input > div.inner > input').before('<span class="chip">' + escapeHtml(string) + chipAddition + '</span>');
    //   updateLimiter();
}

function getChips() {
    var result = '';
    $('div.chips_input > div.inner > span').each(function () {
        result = result + '' + $(this).html() + ', ';
    });
    var result = result.substring(0, result.length - 2); // crop comma
    return result;
}

// function updateLimiter() {
//   inverted = true;
//   var max = $('div.chips_input').attr('data-limit');
//   var cur = $('div.chips_input > div.inner > span').length;

//   if(max !== undefined && max !== false) {
//     if(inverted) {
//       cur = max - cur;
//     }

//     $('div.chips_input > label > span.limit').html('('+cur+'/'+max+')');  

//     // color it when invalid
//     if(cur == max && inverted == false || cur == 0 && inverted == true) {
//       $('div.chips_input > label > span.limit').css('color','var(--invalid)');
//     }else {
//       $('div.chips_input > label > span.limit').css('color','inherit');
//     }
//   }
// }

function escapeHtml(unsafe) {
    return unsafe
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

function uploadProductsByClick(id) {
    var productName = document.getElementById('productName').value;
    var productDesc = document.getElementById('productDesc').value;
    var productPrice = document.getElementById('productPrice').value;
    var productWeight = document.getElementById('productWeight').value;

    if (productName !== '' && productDesc !== '' && productPrice !== '' && productWeight !== '' && ProductImageCollection.length !== 0 && comboQuantityArray.length !== 0) {
        document.getElementById(id).innerHTML = `Uploading <i class="fas fa-spinner fa-spin"></i>`;
        const KEYWORDS = createKeywords([...[productName], ...SearchChips])
        const data = {
            name: productName,
            description: productDesc,
            price: productPrice,
            comboQunatity: comboQuantityArray,
            images: ProductImageCollection,
            keywords: KEYWORDS,
            weight: `${productWeight}/gm`,
            keywordChips: SearchChips,
            date: firebase.firestore.Timestamp.fromDate(new Date())
        }
        firebase.firestore().collection("HKSProducts").add(data).then(() => {
            swal("Successfully....!", "Product uploaded successfully in database collection name of HKSProducts", 'success').then(() => {
                document.getElementById('productName').value = '';
                document.getElementById('productDesc').value = '';
                document.getElementById('productPrice').value = '';
                document.getElementById('productWeight').value = '';
                comboQuantityArray = [];
                ProductImageCollection = [];
                SearchChips = [];
                $('.inner > span.chip').remove();
                $('#renderComboQuantityDiscount > tr').remove();
                document.getElementById('renderTableOfCombo').classList.add('d-none');
                document.getElementById('scroll-pimages-chips').classList.add('d-none');
                document.getElementById('scroll-pimages-chips').innerHTML = '';
                document.getElementById(id).innerHTML = `Upload Product <i class="fas fa-arrow-right mx-2"></i>`;
            })
        })
    } else {
        document.getElementById(id).innerHTML = `Upload Product <i class="fas fa-arrow-right mx-2"></i>`;
        swal(comboQuantityArray.length === 0 ? "Please enter a combo quantity and discount." : "");
        swal(ProductImageCollection.length === 0 ? "Please enter a price for the product." : "");
        swal(productWeight === '' ? "Please enter a Weight for the product." : "");
        swal(productPrice === '' ? "Please enter a Price for the product." : "");
        swal(productDesc === '' ? "Please enter a desc for the product." : "");
        swal(productName === '' ? "Please enter a name for the product." : "");
    }
}
